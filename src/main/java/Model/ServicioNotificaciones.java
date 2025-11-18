package Model;

public class ServicioNotificaciones {

    private static EnviadorCorreo enviadorCorreo = null;
    private static EnviadorMensajes enviadorMensajes = null;

    private static String correoConfigurado;
    private static String passwordApp;
    private static String sidTwilio;
    private static String tokenTwilio;
    private static String numeroTwilio;

    public static void configurarCorreo(String correo, String password) {
        correoConfigurado = correo;
        passwordApp = password;
        try {
            enviadorCorreo = new EnviadorCorreo(correoConfigurado, passwordApp);
            System.out.println("ServicioNotificaciones: correo configurado: " + correo);
        } catch (Exception e) {
            enviadorCorreo = null;
            System.err.println("No se pudo inicializar EnviadorCorreo: " + e.getMessage());
        }
    }

    public static void configurarMensajes(String sid, String token, String numero) {
        sidTwilio = sid;
        tokenTwilio = token;
        numeroTwilio = numero;
        try {
            enviadorMensajes = new EnviadorMensajes(sidTwilio, tokenTwilio, numeroTwilio);
            System.out.println("ServicioNotificaciones: mensajeria configurada: " + numeroTwilio);
        } catch (Exception e) {
            enviadorMensajes = null;
            System.err.println("No se pudo inicializar EnviadorMensajes: " + e.getMessage());
        }
    }

    public static void notificar(Cliente c, String titulo, String mensaje) {
        if (c == null) return;

        Notificacion n = new Notificacion(titulo, mensaje);
        c.agregarNotificacion(n);

        if (c.getCorreo() != null && !c.getCorreo().isBlank()) {
            notificarCorreo(c.getCorreo(), titulo, mensaje);
        }

        if (c.getTelefono() != null && !c.getTelefono().isBlank()) {
            String tel = normalizarTelefono(c.getTelefono());
            notificarSms(tel, titulo + " - " + mensaje);
        }
    }

    public static void notificarCorreo(String destino, String asunto, String cuerpo) {
        if (destino == null || destino.isBlank()) return;
        if (enviadorCorreo != null) {
            try {
                enviadorCorreo.enviarCorreoAsincrono(destino, asunto, cuerpo);
            } catch (Exception e) {
                System.err.println("ERROR al enviar correo real: " + e.getMessage());
            }
        } else {
            System.out.println("[EMAIL] -> " + destino + " | " + asunto + " | " + cuerpo);
        }
    }

    public static void notificarSms(String numero, String texto) {
        if (numero == null || numero.isBlank()) return;
        if (enviadorMensajes != null) {
            try {
                enviadorMensajes.enviarSms(numero, texto);
            } catch (Exception e) {
                System.err.println("ERROR al enviar SMS real: " + e.getMessage());
            }
        } else {
            System.out.println("[SMS] -> " + numero + " | " + texto);
        }
    }

    public static String normalizarTelefono(String telefono) {
        if (telefono == null) return null;
        String t = telefono.trim().replaceAll("[\\s()-]", "");
        if (t.startsWith("+")) return t;
        if (t.startsWith("57") && t.length() > 8) return "+" + t;
        return "+57" + t;
    }

    public static void verificarSaldoBajo(Monedero m, double umbral) {
        if (m == null || m.getCliente() == null) return;
        if (m.getSaldo() <= umbral) {
            String asunto = "Saldo bajo en " + m.getNombreMonedero();
            String cuerpo = "Tu monedero tiene " + String.format("%.2f", m.getSaldo());
            notificar(m.getCliente(), asunto, cuerpo);
        }
    }
}
