package pe.agrodirecto.config;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import pe.agrodirecto.PruebaIntegracion;

/** CORS solo acepta los orígenes configurados: el preflight de cualquier otro origen se rechaza. */
@TestPropertySource(properties = "agrodirecto.origenes-permitidos=https://frontend.agrodirecto.pe")
class CorsTest extends PruebaIntegracion {

    @Test
    void origenPermitidoPasaElPreflight() throws Exception {
        mvc.perform(options("/api/auth/login")
                        .header("Origin", "https://frontend.agrodirecto.pe")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://frontend.agrodirecto.pe"));
    }

    @Test
    void origenNoListadoEsRechazado() throws Exception {
        mvc.perform(options("/api/auth/login")
                        .header("Origin", "https://malicioso.workers.dev")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }
}