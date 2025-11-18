package Controller;

import Model.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.time.LocalDate;

public class BeneficioController {

    @FXML private ListView<String> lvBeneficios;
    @FXML private Label lblPuntos;
    @FXML private Label lblRango;
    @FXML private Label lblBeneficioActivo;
    @FXML private Button btnCanjear;

    private MainController mainController;

    public void setMainController(MainController mc) {
        this.mainController = mc;
        Platform.runLater(this::inicializar);
    }

    private void inicializar() {
        lvBeneficios.getItems().clear();
        if (mainController == null) return;
        for (Beneficio b : mainController.getSistema().getBeneficiosDisponibles()) {
            lvBeneficios.getItems().add(b.getNombre() + " — Pts: " + b.getPuntosRequeridos() + " — " + b.getDescripcion());
        }
        actualizarDatosCliente();
    }

    private void actualizarDatosCliente() {
        Cliente c = mainController.getCurrentCliente();
        if (c == null) {
            lblPuntos.setText("0");
            lblRango.setText("BRONCE");
            lblBeneficioActivo.setText("Ninguno");
            btnCanjear.setDisable(true);
            return;
        }
        lblPuntos.setText(String.valueOf(c.getPuntosActuales()));
        lblRango.setText(c.getRango().name());

        String texto = "";
        if (c.getBeneficioTransferencia() != null) texto += c.getBeneficioTransferencia().getNombre() + "  ";
        if (c.getBeneficioRetiros() != null) texto += c.getBeneficioRetiros().getNombre() + " (vence: " + c.getFechaExpiracionRetiros() + ")";
        lblBeneficioActivo.setText(texto.isBlank() ? "Ninguno" : texto);
        btnCanjear.setDisable(false);
    }

    @FXML
    private void onCanjear() {
        Cliente c = mainController.getCurrentCliente();
        if (c == null) { showError("Debe iniciar sesión."); return; }
        String sel = lvBeneficios.getSelectionModel().getSelectedItem();
        if (sel == null) { showError("Seleccione un beneficio."); return; }
        String nombre = sel.split(" — ")[0].trim();
        Beneficio b = mainController.getSistema().getBeneficiosDisponibles().stream()
                .filter(x -> x.getNombre().equalsIgnoreCase(nombre)).findFirst().orElse(null);
        if (b == null) { showError("Beneficio inválido."); return; }
        if (c.getPuntosActuales() < b.getPuntosRequeridos()) { showError("No tienes puntos suficientes."); return; }

        if (b.getTipo() == Beneficio.Tipo.BONO_SALDO) {
            c.restarPuntosActuales(b.getPuntosRequeridos());
            b.aplicarBeneficioACliente(c);
            showInfo("Bono aplicado", "Se aplicó el bono de saldo.");
            actualizarDatosCliente();
            return;
        }

        if (b.getTipo() == Beneficio.Tipo.DESCUENTO_TRANSFERENCIA) {
            if (c.getBeneficioTransferencia() != null) { showError("Ya tienes descuento activo."); return; }
            c.restarPuntosActuales(b.getPuntosRequeridos());
            c.setBeneficioTransferencia(b);
            showInfo("Beneficio activado", "Descuento activado.");
            actualizarDatosCliente();
            return;
        }

        if (b.getTipo() == Beneficio.Tipo.MES_SIN_CARGO_RETIROS) {
            if (c.getBeneficioRetiros() != null && c.getFechaExpiracionRetiros() != null &&
                    !LocalDate.now().isAfter(c.getFechaExpiracionRetiros())) { showError("Ya tienes retiros gratis."); return; }
            c.restarPuntosActuales(b.getPuntosRequeridos());
            c.setBeneficioRetiros(b, LocalDate.now().plusDays(30));
            showInfo("Beneficio activado", "Retiros sin cargo por 30 días activados.");
            actualizarDatosCliente();
        }
    }

    private void showError(String m) { Alert a = new Alert(Alert.AlertType.ERROR); a.setHeaderText("Error"); a.setContentText(m); a.showAndWait(); }
    private void showInfo(String h, String m) { Alert a = new Alert(Alert.AlertType.INFORMATION); a.setHeaderText(h); a.setContentText(m); a.showAndWait(); }
}
