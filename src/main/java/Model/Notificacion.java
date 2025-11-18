package Model;

import java.time.LocalDate;

public class Notificacion{

    private String titulo;
    private String mensaje;
    private LocalDate fechaEnvio;
    private String tipo;

    public Notificacion(String titulo, String mensaje) {
        this.titulo = titulo;
        this.mensaje = mensaje;
        this.fechaEnvio = LocalDate.now();
        this.tipo = "GENERAL";
    }
}
