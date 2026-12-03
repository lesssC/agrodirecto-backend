package pe.agrodirecto.config;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.ResultActions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import pe.agrodirecto.PruebaIntegracion;

@TestPropertySource(properties = "agrodirecto.limite-auth-por-minuto=3")
class RateLimitTest extends PruebaIntegracion {

    private ResultActions intentarLogin() throws Exception {
        return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"nadie@correo.pe\",\"password\":\"incorrecta\"}"));
    }

    @Test
    void elIntentoSiguienteAlLimiteRecibe429() throws Exception {
        for (int i = 0; i < 3; i++) {
            intentarLogin();
        }
        intentarLogin()
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.regla").value("DEMASIADAS_PETICIONES"));
    }
}