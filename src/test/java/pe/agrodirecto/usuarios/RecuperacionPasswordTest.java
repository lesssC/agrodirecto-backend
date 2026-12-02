package pe.agrodirecto.usuarios;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.URI;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.web.util.UriComponentsBuilder;

import jakarta.annotation.Resource;
import pe.agrodirecto.PruebaIntegracion;
import pe.agrodirecto.usuarios.servicio.CorreoService;

@Import(RecuperacionPasswordTest.ConfiguracionCorreo.class)
class RecuperacionPasswordTest extends PruebaIntegracion {

    @Resource
    private CorreoCapturador correo;

    @Test
    void solicitaCorreoCambiaLaContrasenaEInvalidaElToken() throws Exception {
        postCon(null, "/api/auth/recuperar-password", "{\"email\":\"donlucho@correo.pe\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").exists());
        String tokenRecuperacion = UriComponentsBuilder.fromUri(URI.create(correo.enlace))
                .build().getQueryParams().getFirst("token");
        postCon(null, "/api/auth/restablecer-password",
                "{\"token\":\"" + tokenRecuperacion + "\",\"nuevaPassword\":\"nuevaSegura123\"}")
                .andExpect(status().isOk());
        postCon(null, "/api/auth/login",
                "{\"email\":\"donlucho@correo.pe\",\"password\":\"nuevaSegura123\"}")
                .andExpect(status().isOk());
        postCon(null, "/api/auth/restablecer-password",
                "{\"token\":\"" + tokenRecuperacion + "\",\"nuevaPassword\":\"otraSegura123\"}")
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void noRevelaSiUnCorreoExiste() throws Exception {
        postCon(null, "/api/auth/recuperar-password", "{\"email\":\"noexiste@correo.pe\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    static class CorreoCapturador implements CorreoService {
        String enlace;

        @Override
        public void enviarRecuperacion(String destinatario, String nombre, String enlace) {
            this.enlace = enlace;
        }
    }

    @TestConfiguration
    static class ConfiguracionCorreo {
        @Bean
        @Primary
        CorreoCapturador correoCapturador() {
            return new CorreoCapturador();
        }
    }
}
