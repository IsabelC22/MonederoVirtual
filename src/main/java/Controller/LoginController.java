package Controller;

import Model.Cliente;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField tfCedula;
    @FXML private PasswordField pfPassword;

    private MainController main;

    public void setMainController(MainController main) {
        this.main = main;
    }

    @FXML
    private void onEntrar() {

        if (main == null || main.getSistema() == null) {
            System.err.println("ERROR: MainController no asignado en LoginController");
            return;
        }

        String ced = tfCedula.getText();
        String pass = pfPassword.getText();

        Cliente c = main.getSistema().buscarCliente(ced);

        if (c == null) {
            tfCedula.setStyle("-fx-border-color: red;");
            return;
        }

        if (!c.autenticar(pass)) {
            pfPassword.setStyle("-fx-border-color: red;");
            return;
        }

        main.iniciarSesionComo(c);
    }
}
