package Controller;

import Model.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;

public class MonederoController {

    @FXML private TextField tfNombre;
    @FXML private ListView<String> lvMonederos;
    @FXML private ComboBox<MonederoTipo> cbTipo;
    @FXML private TextField tfMonto;
    @FXML private Button btnDepositar;
    @FXML private Button btnRetirar;
    @FXML private Label lblRetiroCargo;
    @FXML private DatePicker dpFechaEjecucion;
    @FXML private ComboBox<TipoFrecuencia> cbFrecuenciaDeposit;

    private MainController mainController;

    public void setMainController(MainController mc) {
        this.mainController = mc;
        Platform.runLater(() -> {
            if (cbTipo != null) cbTipo.getItems().setAll(MonederoTipo.values());
            if (cbFrecuenciaDeposit != null) cbFrecuenciaDeposit.getItems().setAll(TipoFrecuencia.values());
            cargarMonederosSesion();
            actualizarLabelCargoRetiro();
        });
    }

    private void actualizarLabelCargoRetiro() {
        Cliente c = mainController.getCurrentCliente();
        if (c == null) {
            if (lblRetiroCargo != null)
                lblRetiroCargo.setText("Cargo por retiro: " + SistemaMonederoVirtual.BASE_WITHDRAW_FEE);
        } else {
            double com = mainController.getSistema().calcularComisionRetiroParaCliente(c);
            if (lblRetiroCargo != null)
                lblRetiroCargo.setText("Cargo por retiro (efectivo): " + String.format("%.2f", com));
        }
    }

    private void cargarMonederosSesion() {
        if (lvMonederos == null) return;
        lvMonederos.getItems().clear();
        Cliente c = mainController.getCurrentCliente();
        if (c == null) return;

        for (Monedero m : c.getListaMonederos()) {
            lvMonederos.getItems().add(formatMonederoItem(m));
        }
        actualizarLabelCargoRetiro();
    }

    private String formatMonederoItem(Monedero m) {
        return m.getNombreMonedero() + " | ID: " + m.getIdMonedero() + " | Tipo: " + m.getTipo() + " | Saldo: " + String.format("%.2f", m.getSaldo());
    }

    @FXML
    private void onCrearMonedero() {
        Cliente c = mainController.getCurrentCliente();
        if (c == null) { showError("Debe iniciar sesión."); return; }

        String nombreMon = tfNombre.getText() == null ? "" : tfNombre.getText().trim();
        if (nombreMon.isEmpty()) { showError("Debe ingresar un nombre para el monedero."); return; }

        if (c.existeNombreMonedero(nombreMon)) { showError("Ese nombre de monedero ya existe. Use uno diferente."); return; }

        MonederoTipo tipo = cbTipo.getValue();
        if (tipo == null) { showError("Seleccione un tipo de monedero."); return; }

        Monedero nuevo = new Monedero("M-" + System.currentTimeMillis(), nombreMon, tipo);
        c.agregarMonedero(nuevo);

        cargarMonederosSesion();
        tfNombre.clear();

        showInfo("Monedero creado", "Monedero creado correctamente.");
    }

    @FXML
    private void onDepositar() {
        Cliente sesion = mainController.getCurrentCliente();
        if (sesion == null) { showError("Debe iniciar sesión para depositar."); return; }

        String seleccionado = lvMonederos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) { showError("Seleccione un monedero de la lista."); return; }

        String nombre = extraerNombreDeItem(seleccionado);
        if (nombre == null) { showError("Formato inválido."); return; }

        double monto = parseDouble(tfMonto.getText());
        if (monto <= 0) { showError("Ingrese un monto válido mayor que 0."); return; }

        LocalDate fechaProg = (dpFechaEjecucion == null) ? null : dpFechaEjecucion.getValue();
        TipoFrecuencia freq = (cbFrecuenciaDeposit == null) ? null : cbFrecuenciaDeposit.getValue();

        SistemaMonederoVirtual sys = mainController.getSistema();

        Monedero destino = sesion.buscarMonederoPorNombre(nombre);
        if (destino == null) { showError("Monedero destino no encontrado."); return; }

        if (fechaProg != null && fechaProg.isAfter(LocalDate.now())) {
            TransaccionProgramada tp = new TransaccionProgramada(
                    "TP-" + System.currentTimeMillis(),
                    TransaccionProgramada.TipoTP.DEPOSITO, sesion, destino, sesion, destino, monto, fechaProg, (freq == null ? TipoFrecuencia.UNICA : freq)
            );
            sys.programarTransaccion(tp);
            showInfo("Depósito programado", "Depósito programado para " + fechaProg + " (" + (freq==null?"UNICA":freq) + ").");
            tfMonto.clear();
            if (dpFechaEjecucion != null) dpFechaEjecucion.setValue(null);
            if (cbFrecuenciaDeposit != null) cbFrecuenciaDeposit.setValue(null);
            return;
        }

        boolean ok = sesion.realizarDeposito(nombre, monto, sys.getSistemaPuntos());
        if (!ok) { showError("Error al depositar."); return; }

        Deposito d = new Deposito("DEP-" + System.currentTimeMillis(), LocalDate.now(), monto, destino);
        sys.registrarEnHistorial(d);

        cargarMonederosSesion();
        tfMonto.clear();

        showInfo("Depósito", "Depósito realizado correctamente.");
    }

    @FXML
    private void onRetirar() {
        Cliente sesion = mainController.getCurrentCliente();
        if (sesion == null) { showError("Debe iniciar sesión para retirar."); return; }

        String seleccionado = lvMonederos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) { showError("Seleccione un monedero."); return; }

        String nombre = extraerNombreDeItem(seleccionado);
        if (nombre == null) { showError("Formato inválido."); return; }

        double monto = parseDouble(tfMonto.getText());
        if (monto <= 0) { showError("Ingrese un monto válido mayor que 0."); return; }

        double comision = mainController.getSistema().calcularComisionRetiroParaCliente(sesion);
        boolean ok = sesion.realizarRetiro(nombre, monto, mainController.getSistema().getSistemaPuntos(), comision);

        if (!ok) { showError("Saldo insuficiente o error al retirar."); return; }

        Monedero m = sesion.buscarMonederoPorNombre(nombre);
        Retiro r = new Retiro("RET-" + System.currentTimeMillis(), LocalDate.now(), monto, m, comision);
        mainController.getSistema().registrarEnHistorial(r);

        cargarMonederosSesion();
        tfMonto.clear();

        showInfo("Retiro", "Retiro realizado correctamente. Cargo: " + comision);
        actualizarLabelCargoRetiro();

        ServicioNotificaciones.verificarSaldoBajo(m, SistemaMonederoVirtual.SALDO_ALERTA_THRESHOLD);
    }

    private String extraerNombreDeItem(String item) {
        if (item == null || !item.contains(" | ")) return null;
        return item.split(" \\| ")[0].trim();
    }

    private double parseDouble(String s) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return 0; }
    }

    private void showError(String m) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText("Error");
        a.setContentText(m);
        a.showAndWait();
    }

    private void showInfo(String h, String m) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(h);
        a.setContentText(m);
        a.showAndWait();
    }
}
