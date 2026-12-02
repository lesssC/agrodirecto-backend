package pe.agrodirecto.usuarios.servicio;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.agrodirecto.compartido.error.ReglaNegocioException;
import pe.agrodirecto.usuarios.dominio.TokenRecuperacionPassword;
import pe.agrodirecto.usuarios.dominio.Usuario;
import pe.agrodirecto.usuarios.repositorio.TokenRecuperacionPasswordRepository;
import pe.agrodirecto.usuarios.repositorio.UsuarioRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecuperacionPasswordService {

    private final UsuarioRepository usuarios;
    private final TokenRecuperacionPasswordRepository tokens;
    private final PasswordEncoder passwordEncoder;
    private final CorreoService correoService;
    private final Clock reloj;
    private final SecureRandom random = new SecureRandom();

    @Value("${agrodirecto.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    @Transactional
    public void solicitar(String email) {
        String normalizado = email.trim().toLowerCase(Locale.ROOT);
        usuarios.findByEmailIgnoreCase(normalizado)
                .filter(Usuario::estaActivo)
                .ifPresent(this::crearYEnviarToken);
    }

    @Transactional
    public void restablecer(String tokenPlano, String nuevaPassword) {
        LocalDateTime ahora = LocalDateTime.now(reloj);
        TokenRecuperacionPassword recuperacion = tokens.findByTokenHash(hash(tokenPlano))
                .orElseThrow(RecuperacionPasswordService::tokenInvalido);
        if (recuperacion.estaExpirado(ahora)) {
            tokens.delete(recuperacion);
            throw tokenInvalido();
        }
        Usuario usuario = recuperacion.getUsuario();
        if (!usuario.estaActivo()) {
            throw tokenInvalido();
        }
        usuario.setPasswordHash(passwordEncoder.encode(nuevaPassword));
        tokens.deleteByUsuarioId(usuario.getId());
    }

    private void crearYEnviarToken(Usuario usuario) {
        tokens.deleteByUsuarioId(usuario.getId());
        String tokenPlano = generarToken();
        LocalDateTime ahora = LocalDateTime.now(reloj);
        TokenRecuperacionPassword recuperacion = new TokenRecuperacionPassword();
        recuperacion.setUsuario(usuario);
        recuperacion.setTokenHash(hash(tokenPlano));
        recuperacion.setCreadoEn(ahora);
        recuperacion.setExpiraEn(ahora.plusMinutes(30));
        tokens.save(recuperacion);
        String enlace = UriComponentsBuilder.fromUriString(frontendUrl)
                .path("/restablecer-password")
                .queryParam("token", tokenPlano)
                .build()
                .toUriString();
        try {
            correoService.enviarRecuperacion(usuario.getEmail(), usuario.getNombre(), enlace);
        } catch (MailException e) {
            // La respuesta publica sigue siendo generica: no revela si el correo existe ni si el SMTP fallo.
            log.error("No se pudo enviar el correo de recuperacion a {}.", usuario.getEmail(), e);
        }
    }

    private String generarToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String hash(String valor) {
        try {
            byte[] resultado = MessageDigest.getInstance("SHA-256")
                    .digest(valor.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(resultado);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no esta disponible.", e);
        }
    }

    private static ReglaNegocioException tokenInvalido() {
        return new ReglaNegocioException(null, "El enlace de recuperacion es invalido o ya expiro.");
    }
}
