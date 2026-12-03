package pe.agrodirecto.usuarios.servicio;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CorreoSmtpService implements CorreoService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String remitente;

    @Override
    public void enviarRecuperacion(String destinatario, String nombre, String enlace) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(destinatario);
        mensaje.setSubject("Recupera tu contrasena de AgroDirecto");
        mensaje.setText("""
                Hola %s:

                Recibimos una solicitud para cambiar tu contrasena.

                Abre el siguiente enlace:
                %s

                Este enlace vence en 30 minutos y solo se puede utilizar una vez.
                Si no solicitaste este cambio, ignora el correo.
                """.formatted(nombre, enlace));
        mailSender.send(mensaje);
    }
}
