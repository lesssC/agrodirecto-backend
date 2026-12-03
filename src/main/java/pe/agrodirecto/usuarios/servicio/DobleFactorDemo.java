package pe.agrodirecto.usuarios.servicio;

import java.util.Map;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.agrodirecto.config.AgroDirectoProperties;
import pe.agrodirecto.usuarios.repositorio.UsuarioRepository;
import pe.agrodirecto.usuarios.seguridad.CifradoSecretos;

/**
 * Solo para la demostración: activa el segundo factor de las cuentas demo con secretos conocidos, para poder
 * agregarlos a una app de autenticación durante la presentación. Se desactiva con DOBLE_FACTOR_DEMO=false.
 * Los secretos vienen de DEMO_TOTP_ADMIN y DEMO_TOTP_AGENTE (en local tienen un valor por defecto).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DobleFactorDemo implements ApplicationRunner {

    private final UsuarioRepository usuarios;
    private final CifradoSecretos cifrado;
    private final AgroDirectoProperties propiedades;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        var seguridad = propiedades.seguridad();
        if (!seguridad.dobleFactorDemo()) {
            return;
        }
        Map<String, String> secretos = Map.of(
                "admin@agrodirecto.pe", exigir(seguridad.demoTotpAdmin(), "DEMO_TOTP_ADMIN"),
                "promotora@agrodirecto.pe", exigir(seguridad.demoTotpAgente(), "DEMO_TOTP_AGENTE"));
        secretos.forEach((email, secreto) -> usuarios.findByEmailIgnoreCase(email)
                .filter(u -> !u.isTotpActivo())
                .ifPresent(u -> {
                    u.setTotpSecreto(cifrado.cifrar(secreto));
                    u.setTotpActivo(true);
                    log.warn("Segundo factor de DEMOSTRACIÓN activado para {}. Desactívalo en producción "
                            + "(DOBLE_FACTOR_DEMO=false).", email);
                }));
    }

    private static String exigir(String valor, String variable) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("DOBLE_FACTOR_DEMO=true requiere la variable " + variable + ".");
        }
        return valor;
    }
}