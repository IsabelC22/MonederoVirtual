package Model;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

public class EnviadorMensajes {

    private final String numeroTwilio;

    public EnviadorMensajes(String sid, String token, String numeroTwilio) {
        System.out.println("Inicializando Twilio...");
        Twilio.init(sid, token);
        this.numeroTwilio = numeroTwilio;
    }

    public void enviarSms(String numeroDestino, String texto) {
        try {

            if (!numeroDestino.startsWith("+")) {
                throw new IllegalArgumentException("El número de destino debe iniciar con + (E.164): " + numeroDestino);
            }

            Message msg = Message.creator(
                    new PhoneNumber(numeroDestino),
                    new PhoneNumber(numeroTwilio),
                    texto
            ).create();

            System.out.println("SMS enviado a " + numeroDestino + " | SID: " + msg.getSid());

        } catch (Exception e) {
            System.err.println("ERROR ENVIANDO SMS a " + numeroDestino + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void enviarWhatsapp(String numeroDestino, String texto) {
        try {

            if (!numeroDestino.startsWith("+")) {
                throw new IllegalArgumentException("El número de destino debe iniciar con + para WhatsApp");
            }

            Message msg = Message.creator(
                    new PhoneNumber("whatsapp:" + numeroDestino),
                    new PhoneNumber("whatsapp:" + numeroTwilio),
                    texto
            ).create();

            System.out.println("WhatsApp enviado a " + numeroDestino + " | SID: " + msg.getSid());

        } catch (Exception e) {
            System.err.println("ERROR ENVIANDO WHATSAPP a " + numeroDestino + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
