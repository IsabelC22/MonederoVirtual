package Controller;

import Model.*;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class PerfilController {

    @FXML private Label lblNombre;
    @FXML private Label lblCedula;
    @FXML private Label lblCorreo;
    @FXML private Label lblTelefono;
    @FXML private Label lblRango;
    @FXML private Label lblPuntos;
    @FXML private Label lblBeneficioActivo;

    private MainController main;

    public void setMainController(MainController main) { this.main = main; }

    public void cargarDatos() {
        if (main == null) return;
        Cliente c = main.getCurrentCliente();
        if (c == null) return;
        lblNombre.setText(c.getNombre());
        lblCedula.setText(c.getCedula());
        lblCorreo.setText(c.getCorreo());
        lblTelefono.setText(c.getTelefono());
        lblRango.setText(c.getRango().name());
        lblPuntos.setText(String.valueOf(c.getPuntosTotales()));

        String texto = "";
        if (c.getBeneficioTransferencia() != null) texto += c.getBeneficioTransferencia().getNombre() + "  ";
        if (c.getBeneficioRetiros() != null) texto += c.getBeneficioRetiros().getNombre() + " (vence: " + c.getFechaExpiracionRetiros() + ")";
        lblBeneficioActivo.setText(texto.isBlank() ? "Ninguno" : texto);
    }

    @FXML
    private void onGenerarReporte() {
        if (main == null) return;
        Cliente c = main.getCurrentCliente();
        if (c == null) return;
        main.getSistema().generarYEnviarReporte(c);
    }
}
