package Controller;

import Model.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class MainController {

    @FXML private StackPane centerPane;
    @FXML private Label lblSesion;

    @FXML private Button btnClientes;
    @FXML private Button btnTransacciones;
    @FXML private Button btnBeneficios;
    @FXML private Button btnMonederos;
    @FXML private Button btnPerfil;
    @FXML private Button btnLogin;
    @FXML private Button btnLogout;

    private SistemaMonederoVirtual sistema;
    private Cliente currentCliente;

    public void setSistema(SistemaMonederoVirtual sistema) {
        this.sistema = sistema;
        actualizarEstadoMenu();
    }

    public SistemaMonederoVirtual getSistema() {
        return sistema;
    }

    public Cliente getCurrentCliente() {
        return currentCliente;
    }

    private void cargarPanel(String ruta) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(ruta));
            Node nodo = loader.load();

            Object child = loader.getController();

            if (child instanceof LoginController c) c.setMainController(this);
            if (child instanceof ClienteController c) c.setMainController(this);
            if (child instanceof PerfilController c) {
                c.setMainController(this);
                c.cargarDatos();
            }
            if (child instanceof BeneficioController c) c.setMainController(this);
            if (child instanceof MonederoController c) c.setMainController(this);
            if (child instanceof TransaccionController c) c.setMainController(this);

            centerPane.getChildren().setAll(nodo);

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("ERROR cargando panel: " + ruta);
        }
    }

    @FXML
    private void onClientes() {
        cargarPanel("/App/monederoVirtual/panel_clientes.fxml");
    }

    @FXML
    public void onLogin() {
        cargarPanel("/App/monederoVirtual/panel_login.fxml");
    }

    @FXML
    public void onPerfil() {
        if (currentCliente == null) {
            lblSesion.setText("Sesión: Ninguna");
            return;
        }
        cargarPanel("/App/monederoVirtual/panel_perfil.fxml");
    }

    @FXML
    private void onBeneficios() {
        if (currentCliente == null) return;
        cargarPanel("/App/monederoVirtual/panel_beneficios.fxml");
    }

    @FXML
    private void onTransacciones() {
        if (currentCliente == null) return;
        cargarPanel("/App/monederoVirtual/panel_transaccion.fxml");
    }

    @FXML
    private void onMonederos() {
        if (currentCliente == null) return;
        cargarPanel("/App/monederoVirtual/panel_monedero.fxml");
    }

    @FXML
    private void onLogout() {
        currentCliente = null;
        lblSesion.setText("Sesión: Ninguna");
        centerPane.getChildren().clear();
        actualizarEstadoMenu();
    }

    public void iniciarSesionComo(Cliente c) {
        this.currentCliente = c;
        lblSesion.setText("Sesión: " + c.getNombre());
        actualizarEstadoMenu();
        cargarPanel("/App/monederoVirtual/panel_perfil.fxml");
    }

    private void actualizarEstadoMenu() {
        boolean sesion = this.currentCliente != null;

        if (btnClientes != null) btnClientes.setDisable(false);
        if (btnLogin != null) btnLogin.setDisable(false);

        if (btnBeneficios != null) btnBeneficios.setDisable(!sesion);
        if (btnTransacciones != null) btnTransacciones.setDisable(!sesion);
        if (btnMonederos != null) btnMonederos.setDisable(!sesion);
        if (btnPerfil != null) btnPerfil.setDisable(!sesion);

        if (btnLogin != null) btnLogin.setDisable(sesion);
        if (btnLogout != null) btnLogout.setDisable(!sesion);
    }
}
