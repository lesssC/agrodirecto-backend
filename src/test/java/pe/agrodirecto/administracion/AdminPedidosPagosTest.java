package pe.agrodirecto.administracion;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

import pe.agrodirecto.PruebaIntegracion;

class AdminPedidosPagosTest extends PruebaIntegracion {

    @Test
    void soloLaAdministracionVeLosListados() throws Exception {
        getCon(token(COMPRADOR), "/api/admin/pedidos").andExpect(status().isForbidden());
        getCon(token(COMPRADOR), "/api/admin/pagos").andExpect(status().isForbidden());
        postCon(token(COMPRADOR), "/api/admin/pagos/1/marcar-transferido", null).andExpect(status().isForbidden());
    }

    @Test
    void elListadoDePedidosEstaPaginado() throws Exception {
        getCon(token(ADMIN), "/api/admin/pedidos?pagina=0&tamano=1")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamano").value(1))
                .andExpect(jsonPath("$.total").exists());
    }

    @Test
    void elTamanoMaximoEs100() throws Exception {
        getCon(token(ADMIN), "/api/admin/pagos?tamano=1000")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tamano").value(100));
    }

    @Test
    void marcarUnPagoQueNoExisteDa404() throws Exception {
        postCon(token(ADMIN), "/api/admin/pagos/999999/marcar-transferido", null)
                .andExpect(status().isNotFound());
    }
}