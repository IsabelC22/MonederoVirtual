package Model;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

public class EnviadorCorreo {

    private final Session sesion;
    private final String correoOrigen;

    public EnviadorCorreo(String correoOrigen, String contrasenaApp) {

        this.correoOrigen = correoOrigen;

        Properties props = new Properties();

        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
        props.put("mail.smtp.ssl.protocols", "TLSv1.2");

        this.sesion = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(correoOrigen, contrasenaApp);
            }
        });
    }

    public void enviarCorreoAsincrono(String destinatario, String asunto, String cuerpo) {
        new Thread(() -> {
            try {
                Message msg = new MimeMessage(sesion);
                msg.setFrom(new InternetAddress(correoOrigen));
                msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));
                msg.setSubject(asunto);
                msg.setText(cuerpo);

                Transport.send(msg);

                System.out.println("Correo enviado a " + destinatario);

            } catch (Exception e) {
                System.err.println("ERROR enviando correo: " + e.getMessage());
                e.printStackTrace();
            }
        }).start();
    }
}

