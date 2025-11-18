package Controller;

import Model.Cliente;
import Model.Monedero;
import Model.MonederoTipo;
import Model.SistemaMonederoVirtual;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class ClienteController {

    @FXML private TextField tfNombre;
    @FXML private TextField tfCedula;
    @FXML private TextField tfCorreo;
    @FXML private TextField tfTelefono;
    @FXML private PasswordField pfPassword;
    @FXML private ListView<String> lvClientes;

    private MainController mainController;

    public void setMainController(MainController mc) {
        this.mainController = mc;

        if (mainController.getCurrentCliente() != null) {
            Platform.runLater(() -> {
                mainController.onPerfil();
                showError("Debe cerrar sesión para registrar un nuevo cliente.");
            });
            return;
        }

        Platform.runLater(this::cargarListaClientes);
    }

    private void cargarListaClientes() {
        lvClientes.getItems().clear();
        if (mainController == null || mainController.getSistema() == null) return;

        for (Cliente c : mainController.getSistema().getListaClientes()) {
            lvClientes.getItems().add(c.getNombre() + " - " + c.getCedula());
        }
    }

    @FXML
    private void onRegistrar() {

        String nombre = tfNombre.getText() == null ? "" : tfNombre.getText().trim();
        String cedula = tfCedula.getText() == null ? "" : tfCedula.getText().trim();
        String correo = tfCorreo.getText() == null ? "" : tfCorreo.getText().trim();
        String telefono = tfTelefono.getText() == null ? "" : tfTelefono.getText().trim();
        String password = pfPassword.getText() == null ? "" : pfPassword.getText();

        if (nombre.isEmpty() || cedula.isEmpty() || password.isEmpty()) {
            showError("Nombre, cédula y contraseña son obligatorios.");
            return;
        }

        if (!cedula.matches("\\d+")) {
            showError("La cédula debe contener solo números.");
            return;
        }

        if (!correo.matches("^.+@.+\\..+$")) {
            showError("Correo inválido. Debe tener formato ejemplo@dominio.ext");
            return;
        }

        String tNormalized = telefono.replaceAll("[\\s()-]", "");
        if (tNormalized.startsWith("+")) tNormalized = tNormalized.substring(1);

        if (!tNormalized.matches("\\d+")) {
            showError("Teléfono inválido. Ingrese solo números (ej: 3001234567).");
            return;
        }

        if (!telefono.startsWith("+")) {
            telefono = "+57" + tNormalized;
        } else {
            telefono = "+" + tNormalized;
        }

        SistemaMonederoVirtual sys = mainController.getSistema();
        if (sys.buscarCliente(cedula) != null) {
            showError("Ya existe un cliente con esa cédula.");
            return;
        }

        Cliente c = new Cliente(nombre, cedula, password, correo, telefono);
        Monedero principal = new Monedero("M-" + System.currentTimeMillis(), "Principal", MonederoTipo.AHORRO);
        c.agregarMonedero(principal);

        sys.registrarCliente(c);

        tfNombre.clear();
        tfCedula.clear();
        tfCorreo.clear();
        tfTelefono.clear();
        pfPassword.clear();

        cargarListaClientes();

        showInfo("Registro completo", "Cliente registrado correctamente.");

        mainController.onLogin();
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
