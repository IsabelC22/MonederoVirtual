/*
*Aplicacion que simula el funcionamiento de un monedero virtual
* 18 de noviembre del 2025
* Isabel Cristina Guerra Guzman & Samuel Marín Varón
* GNU GPL V3
 */

package App;

import Controller.MainController;
import Model.SistemaMonederoVirtual;
import Model.ServicioNotificaciones;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Timer;
import java.util.TimerTask;

public class MainApp extends Application {

    private SistemaMonederoVirtual sistema;

    @Override
    public void start(Stage primaryStage) throws Exception {

        sistema = new SistemaMonederoVirtual("MonederoVirtual");

        ServicioNotificaciones.configurarCorreo(
                "sistemamonederovirtual1@gmail.com",
                "rnodghqyyazfmrpa"
        );

        ServicioNotificaciones.configurarMensajes(
                "AC4a7e497a37a0ba4bc243f4840163d15e",
                "5396cbffca92d753017668dfcb5fd7a3",
                "+12283382566"
        );

        Timer timer = new Timer(true);

        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {

                sistema.procesarTransaccionesProgramadas();

                if (!sistema.verificarIntegridadRecursiva()) {

                    System.err.println("INTEGRIDAD: inconsistencia detectada.");

                    ServicioNotificaciones.notificarCorreo(
                            "mamelitolol@gmail.com",
                            "Alerta de Integridad",
                            "Se detectaron inconsistencias en transacciones."
                    );
                }
            }
        }, 10000, 60000);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/App/monederoVirtual/menu_principal.fxml"));

        Scene scene = new Scene(loader.load());

        scene.getStylesheets().add(getClass().getResource("/App/monederoVirtual/styles.css").toExternalForm());
        MainController mainController = loader.getController();
        mainController.setSistema(sistema);

        primaryStage.setScene(scene);
        primaryStage.setTitle("Monedero Virtual");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}

