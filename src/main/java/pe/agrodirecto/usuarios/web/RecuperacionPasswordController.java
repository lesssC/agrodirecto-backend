package pe.agrodirecto.usuarios.web;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import pe.agrodirecto.usuarios.servicio.RecuperacionPasswordService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class RecuperacionPasswordController {

    private final RecuperacionPasswordService servicio;

    @PostMapping("/recuperar-password")
    public MensajeResponse solicitar(@Valid @RequestBody RecuperarPasswordRequest solicitud) {
        servicio.solicitar(solicitud.email());
        return new MensajeResponse("Si el correo esta registrado, recibiras un enlace de recuperacion.");
    }

    @PostMapping("/restablecer-password")
    public MensajeResponse restablecer(@Valid @RequestBody RestablecerPasswordRequest solicitud) {
        servicio.restablecer(solicitud.token(), solicitud.nuevaPassword());
        return new MensajeResponse("La contrasena fue actualizada correctamente.");
    }
}
