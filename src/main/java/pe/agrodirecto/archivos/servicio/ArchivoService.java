package pe.agrodirecto.archivos.servicio;

import java.io.IOException;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import pe.agrodirecto.archivos.web.ArchivoResponse;
import pe.agrodirecto.compartido.error.ReglaNegocioException;

@Service
public class ArchivoService {

    private static final long TAMANIO_MAXIMO = 5L * 1024 * 1024;
    private static final Map<String, String> EXTENSIONES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp");

    private final AlmacenArchivos almacen;

    public ArchivoService(AlmacenArchivos almacen) {
        this.almacen = almacen;
    }

    public ArchivoResponse guardarProducto(MultipartFile archivo) {
        return guardar(archivo, "productos");
    }

    public ArchivoResponse guardarEvidencia(MultipartFile archivo) {
        return guardar(archivo, "evidencias");
    }

    private ArchivoResponse guardar(MultipartFile archivo, String carpeta) {
        validar(archivo);
        try {
            return almacen.guardar(archivo, carpeta, EXTENSIONES.get(archivo.getContentType()));
        } catch (IOException | RuntimeException e) {
            throw new ReglaNegocioException(null, "No se pudo guardar el archivo.");
        }
    }

    private static void validar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ReglaNegocioException("ARCHIVO_TIPO_INVALIDO", "Selecciona una imagen.");
        }
        if (archivo.getSize() > TAMANIO_MAXIMO) {
            throw new ReglaNegocioException("ARCHIVO_DEMASIADO_GRANDE", "La imagen no puede superar los 5 MB.");
        }
        if (!EXTENSIONES.containsKey(archivo.getContentType())) {
            throw new ReglaNegocioException("ARCHIVO_TIPO_INVALIDO", "Solo se permiten imagenes JPG, PNG o WEBP.");
        }
    }
}
