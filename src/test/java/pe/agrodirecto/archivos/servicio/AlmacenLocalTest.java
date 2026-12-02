package pe.agrodirecto.archivos.servicio;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

class AlmacenLocalTest {

    @TempDir
    Path temporal;

    @Test
    void recreaLaCarpetaSiFueEliminadaConLaAplicacionEncendida() throws Exception {
        AlmacenLocal almacen = new AlmacenLocal(temporal.toString());
        almacen.prepararDirectorios();
        Files.delete(temporal.resolve("productos"));
        MockMultipartFile imagen = new MockMultipartFile(
                "archivo", "papa.png", "image/png", new byte[] {1, 2, 3});

        var respuesta = almacen.guardar(imagen, "productos", ".png");

        assertThat(respuesta.url()).startsWith("/archivos/productos/");
        assertThat(Files.list(temporal.resolve("productos"))).hasSize(1);
    }
}
