package pe.agrodirecto.archivos.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import com.cloudinary.Url;

class AlmacenCloudinaryTest {

    private Cloudinary cloudinary;
    private Uploader uploader;
    private AlmacenCloudinary almacen;

    @BeforeEach
    void preparar() {
        cloudinary = mock(Cloudinary.class);
        uploader = mock(Uploader.class);
        when(cloudinary.uploader()).thenReturn(uploader);
        almacen = new AlmacenCloudinary(cloudinary);
    }

    @Test
    void productoSeSubeComoImagenPublicaYConservaLaRespuesta() throws Exception {
        when(uploader.upload(any(byte[].class), anyMap())).thenReturn(Map.of(
                "secure_url", "https://res.cloudinary.com/demo/image/upload/producto.png",
                "format", "png"));
        MockMultipartFile archivo = new MockMultipartFile(
                "archivo", "papa.png", "image/png", new byte[] {1, 2, 3});

        var respuesta = almacen.guardar(archivo, "productos", ".png");

        assertThat(respuesta.url()).isEqualTo("https://res.cloudinary.com/demo/image/upload/producto.png");
        assertThat(respuesta.nombreOriginal()).isEqualTo("papa.png");
        assertThat(respuesta.tipoContenido()).isEqualTo("image/png");
        assertThat(respuesta.tamanio()).isEqualTo(3);

        Map<?, ?> opciones = capturarOpciones();
        assertThat(opciones.get("resource_type")).isEqualTo("image");
        assertThat(opciones.get("type")).isEqualTo("upload");
        assertThat(opciones.get("overwrite")).isEqualTo(false);
        assertThat(opciones.get("public_id").toString()).startsWith("agrodirecto/productos/");
    }

    @Test
    void evidenciaSeSubeComoRecursoAutenticadoYDevuelveUrlFirmada() throws Exception {
        when(uploader.upload(any(byte[].class), anyMap())).thenReturn(Map.of("format", "jpg"));
        Url generadorUrl = mock(Url.class, RETURNS_SELF);
        when(cloudinary.url()).thenReturn(generadorUrl);
        when(generadorUrl.generate(any(String.class))).thenReturn("https://res.cloudinary.com/demo/s--firma--/evidencia.jpg");
        MockMultipartFile archivo = new MockMultipartFile(
                "archivo", "entrega.jpg", "image/jpeg", new byte[] {4, 5});

        var respuesta = almacen.guardar(archivo, "evidencias", ".jpg");

        assertThat(respuesta.url()).isEqualTo("https://res.cloudinary.com/demo/s--firma--/evidencia.jpg");
        Map<?, ?> opciones = capturarOpciones();
        assertThat(opciones.get("type")).isEqualTo("authenticated");
        assertThat(opciones.get("public_id").toString()).startsWith("agrodirecto/evidencias/");
        verify(generadorUrl).secure(true);
        verify(generadorUrl).type("authenticated");
        verify(generadorUrl).signed(true);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private Map<?, ?> capturarOpciones() throws Exception {
        ArgumentCaptor<Map> captor = ArgumentCaptor.forClass(Map.class);
        verify(uploader).upload(any(byte[].class), captor.capture());
        return captor.getValue();
    }
}
