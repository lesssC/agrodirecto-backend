package pe.agrodirecto.catalogo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

import com.jayway.jsonpath.JsonPath;

import pe.agrodirecto.PruebaIntegracion;

class CategoriaAdminTest extends PruebaIntegracion {

    @Test
    void administradorHaceCrudSinPermitirNombresDuplicados() throws Exception {
        String admin = token(ADMIN);
        String creada = postCon(admin, "/api/admin/categorias", "{\"nombre\":\"  Semillas  \"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Semillas"))
                .andReturn().getResponse().getContentAsString();
        Long id = ((Number) JsonPath.read(creada, "$.id")).longValue();

        postCon(admin, "/api/admin/categorias", "{\"nombre\":\"SEMILLAS\"}")
                .andExpect(status().isUnprocessableContent());
        putCon(admin, "/api/admin/categorias/" + id, "{\"nombre\":\"Semillas y granos\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Semillas y granos"));
        mvc.perform(delete("/api/admin/categorias/" + id)
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isNoContent());
    }

    @Test
    void compradorNoAdministraCategoriasYNoSeEliminaUnaCategoriaEnUso() throws Exception {
        postCon(token(COMPRADOR), "/api/admin/categorias", "{\"nombre\":\"Prohibida\"}")
                .andExpect(status().isForbidden());
        Long categoriaEnUso = jdbc.queryForObject(
                "SELECT categoria_id FROM producto ORDER BY id LIMIT 1", Long.class);
        mvc.perform(delete("/api/admin/categorias/" + categoriaEnUso)
                        .header("Authorization", "Bearer " + token(ADMIN)))
                .andExpect(status().isUnprocessableContent());
    }
}
