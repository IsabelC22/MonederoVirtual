package Controller;

import Model.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;

public class TransaccionController {

    @FXML private ComboBox<String> cbMonOrigen;
    @FXML private ComboBox<String> cbMonDestino;
    @FXML private TextField tfMonto;
    @FXML private ComboBox<Cliente> cbClienteDestino;
    @FXML private ComboBox<String> cbMonederoDestino;
    @FXML private ComboBox<String> cbMonOrigenTerceros;
    @FXML private TextField tfMontoTerceros;
    @FXML private DatePicker dpFechaProg;
    @FXML private ComboBox<TipoFrecuencia> cbFrecuenciaProg;
    @FXML private ListView<String> lvHistorial;

    private MainController mainController;

    private <T> void fixComboBox(ComboBox<T> combo) {
        combo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.toString());
                setStyle("-fx-padding: 4 8; -fx-wrap-text: true; -fx-text-overrun: clip;");
            }
        });

        combo.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.toString());
                setStyle("-fx-padding: 4 8; -fx-wrap-text: true; -fx-text-overrun: clip;");
            }
        });
    }

    public void setMainController(MainController mc) {
        this.mainController = mc;

        Platform.runLater(() -> {
            cargarMonederosSesion();
            cargarClientesDestino();

            if (cbFrecuenciaProg != null)
                cbFrecuenciaProg.getItems().setAll(TipoFrecuencia.values());

            cbClienteDestino.valueProperty().addListener((obs, oldVal, newVal) -> {
                cargarMonederosDestino(newVal);
            });

            fixComboBox(cbMonOrigen);
            fixComboBox(cbMonDestino);
            fixComboBox(cbMonOrigenTerceros);
            fixComboBox(cbClienteDestino);
            fixComboBox(cbMonederoDestino);

            actualizarHistorial();
        });
    }

    private void cargarMonederosSesion() {
        Cliente c = mainController.getCurrentCliente();
        if (c == null) return;

        cbMonOrigen.getItems().clear();
        cbMonDestino.getItems().clear();
        cbMonOrigenTerceros.getItems().clear();

        for (Monedero m : c.getListaMonederos()) {
            String nom = m.getNombreMonedero();
            cbMonOrigen.getItems().add(nom);
            cbMonDestino.getItems().add(nom);
            cbMonOrigenTerceros.getItems().add(nom);
        }
    }

    private void cargarClientesDestino() {
        Cliente sesion = mainController.getCurrentCliente();
        cbClienteDestino.getItems().clear();

        for (Cliente c : mainController.getSistema().getListaClientes()) {
            if (!c.getCedula().equals(sesion.getCedula())) {
                cbClienteDestino.getItems().add(c);
            }
        }
    }

    private void cargarMonederosDestino(Cliente c) {
        cbMonederoDestino.getItems().clear();
        if (c == null) return;

        for (Monedero m : c.getListaMonederos()) {
            cbMonederoDestino.getItems().add(m.getNombreMonedero());
        }
    }

    private void actualizarHistorial() {
        if (lvHistorial == null) return;
        lvHistorial.getItems().clear();

        for (String s : mainController.getSistema().getResumenHistorial()) {
            lvHistorial.getItems().add(s);
        }
    }

    @FXML
    private void onTransferirPropia() {

        Cliente sesion = mainController.getCurrentCliente();
        if (sesion == null) { showError("Debe iniciar sesión."); return; }

        String nombreOrigen = cbMonOrigen.getValue();
        String nombreDestino = cbMonDestino.getValue();
        double monto = parseDouble(tfMonto.getText());

        if (nombreOrigen == null || nombreDestino == null) {
            showError("Debe seleccionar monederos válidos.");
            return;
        }
        if (monto <= 0) {
            showError("Ingrese un monto válido mayor que 0.");
            return;
        }

        double comision = mainController.getSistema().calcularComisionTransferenciaParaCliente(sesion);

        boolean ok = sesion.transferir(
                nombreOrigen,
                nombreDestino,
                monto,
                mainController.getSistema().getSistemaPuntos(),
                comision,
                sesion
        );

        if (!ok) {
            showError("No fue posible realizar la transferencia.");
            return;
        }

        showInfo("Transferencia realizada", "Transferencia realizada correctamente.");
        actualizarHistorial();
    }

    @FXML
    private void onTransferirPropiaProgramada() {

        Cliente sesion = mainController.getCurrentCliente();
        if (sesion == null) { showError("Debe iniciar sesión."); return; }

        String nombreOrigen = cbMonOrigen.getValue();
        String nombreDestino = cbMonDestino.getValue();
        double monto = parseDouble(tfMonto.getText());

        if (nombreOrigen == null || nombreDestino == null) {
            showError("Debe seleccionar monederos válidos.");
            return;
        }

        LocalDate fecha = dpFechaProg.getValue();
        if (fecha == null || !fecha.isAfter(LocalDate.now())) {
            showError("Debe elegir una fecha futura.");
            return;
        }

        TipoFrecuencia freq = cbFrecuenciaProg.getValue();
        if (freq == null) freq = TipoFrecuencia.UNICA;

        Monedero ori = sesion.buscarMonederoPorNombre(nombreOrigen);
        Monedero dest = sesion.buscarMonederoPorNombre(nombreDestino);

        if (ori == null || dest == null) {
            showError("Monederos no encontrados.");
            return;
        }

        TransaccionProgramada tp = new TransaccionProgramada(
                "TP-" + System.currentTimeMillis(),
                TransaccionProgramada.TipoTP.TRANSFERENCIA,
                sesion,
                ori,
                sesion,
                dest,
                monto,
                fecha,
                freq
        );

        mainController.getSistema().programarTransaccion(tp);
        showInfo("Programada", "Transferencia programada correctamente.");
    }

    @FXML
    private void onTransferirATerceros() {

        Cliente sesion = mainController.getCurrentCliente();
        if (sesion == null) { showError("Debe iniciar sesión."); return; }

        Cliente clienteDestino = cbClienteDestino.getValue();
        String monederoDest = cbMonederoDestino.getValue();
        String nombreOrigen = cbMonOrigenTerceros.getValue();
        double monto = parseDouble(tfMontoTerceros.getText());

        if (nombreOrigen == null || clienteDestino == null || monederoDest == null) {
            showError("Debe completar todos los campos.");
            return;
        }

        double comision = mainController.getSistema().calcularComisionTransferenciaParaCliente(sesion);

        boolean ok = sesion.transferir(
                nombreOrigen,
                monederoDest,
                monto,
                mainController.getSistema().getSistemaPuntos(),
                comision,
                clienteDestino
        );

        if (!ok) {
            showError("Error al realizar la transferencia.");
            return;
        }

        showInfo("Transferencia enviada", "Transferencia realizada correctamente.");
        actualizarHistorial();
    }

    @FXML
    private void onTransferirATercerosProgramada() {

        Cliente sesion = mainController.getCurrentCliente();
        if (sesion == null) { showError("Debe iniciar sesión."); return; }

        Cliente clienteDestino = cbClienteDestino.getValue();
        String nombreOrigen = cbMonOrigenTerceros.getValue();
        String monederoDest = cbMonederoDestino.getValue();
        double monto = parseDouble(tfMontoTerceros.getText());

        LocalDate fecha = dpFechaProg.getValue();
        if (fecha == null || !fecha.isAfter(LocalDate.now())) {
            showError("Seleccione una fecha futura válida.");
            return;
        }

        TipoFrecuencia freq = cbFrecuenciaProg.getValue();
        if (freq == null) freq = TipoFrecuencia.UNICA;

        Monedero ori = sesion.buscarMonederoPorNombre(nombreOrigen);
        Monedero dest = clienteDestino.buscarMonederoPorNombre(monederoDest);

        if (ori == null || dest == null) {
            showError("Monederos no válidos.");
            return;
        }

        TransaccionProgramada tp = new TransaccionProgramada(
                "TP-" + System.currentTimeMillis(),
                TransaccionProgramada.TipoTP.TRANSFERENCIA,
                sesion,
                ori,
                clienteDestino,
                dest,
                monto,
                fecha,
                freq
        );

        mainController.getSistema().programarTransaccion(tp);
        showInfo("Programada", "Transferencia a terceros programada correctamente.");
    }

    private double parseDouble(String s) {
        try { return Double.parseDouble(s.trim()); }
        catch (Exception e) { return 0; }
    }

    private void showError(String m) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText("Error");
        a.setContentText(m);
        a.showAndWait();
    }

    private void showInfo(String t, String m) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(t);
        a.setContentText(m);
        a.showAndWait();
    }
}
