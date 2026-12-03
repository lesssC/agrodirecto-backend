package pe.agrodirecto.catalogo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import pe.agrodirecto.PruebaIntegracion;

class ArchivosTest extends PruebaIntegracion {

    @Test
    void productorSubeImagenYCompradorNoPuedeSubirlaComoProducto() throws Exception {
        MockMultipartFile imagen = new MockMultipartFile(
                "archivo", "papa.png", "image/png", new byte[] {1, 2, 3, 4});
        mvc.perform(multipart("/api/archivos").file(imagen).param("proposito", "PRODUCTO")
                        .header("Authorization", "Bearer " + token(PRODUCTOR)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value(Matchers.startsWith("/archivos/productos/")))
                .andExpect(jsonPath("$.tipo").value("image/png"));

        mvc.perform(multipart("/api/archivos").file(imagen).param("proposito", "PRODUCTO")
                        .header("Authorization", "Bearer " + token(COMPRADOR)))
                .andExpect(status().isForbidden());
    }

    @Test
    void usuarioAutenticadoSubeEvidenciaYSeRechazaOtroTipo() throws Exception {
        MockMultipartFile evidencia = new MockMultipartFile(
                "archivo", "evidencia.jpg", "image/jpeg", new byte[] {1, 2, 3});
        mvc.perform(multipart("/api/archivos").file(evidencia).param("proposito", "DISPUTA")
                        .header("Authorization", "Bearer " + token(COMPRADOR)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value(Matchers.startsWith("/archivos/evidencias/")));

        MockMultipartFile texto = new MockMultipartFile(
                "archivo", "prueba.txt", "text/plain", "no es imagen".getBytes());
        mvc.perform(multipart("/api/archivos").file(texto).param("proposito", "DISPUTA")
                        .header("Authorization", "Bearer " + token(COMPRADOR)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.regla").value("ARCHIVO_TIPO_INVALIDO"));
    }

    @Test
    void cuentaSuspendidaNoSubeArchivosConUnTokenAnterior() throws Exception {
        String comprador = token(COMPRADOR_NUEVO);
        jdbc.update("UPDATE usuario SET estado = 'SUSPENDIDO' WHERE email = ?", COMPRADOR_NUEVO);
        entityManager.clear();
        MockMultipartFile evidencia = new MockMultipartFile(
                "archivo", "evidencia.jpg", "image/jpeg", new byte[] {1, 2, 3});
        mvc.perform(multipart("/api/archivos").file(evidencia).param("proposito", "DISPUTA")
                        .header("Authorization", "Bearer " + comprador))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.regla").value("RN-23"));
    }
}
