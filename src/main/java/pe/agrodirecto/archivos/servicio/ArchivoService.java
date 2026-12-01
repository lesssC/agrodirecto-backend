package pe.agrodirecto.archivos.servicio;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import pe.agrodirecto.archivos.web.ArchivoResponse;
import pe.agrodirecto.compartido.error.ReglaNegocioException;

@Service
public class ArchivoService {

    private static final long TAMANIO_MAXIMO = 5L * 1024 * 1024;

    private static final Map<String, String> EXTENSIONES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp");

    @Value("${agrodirecto.archivos.directorio:./uploads}")
    private String directorio;

    private Path raiz;

    @PostConstruct
    void prepararDirectorios() {
        try {
            raiz = Path.of(directorio).toAbsolutePath().normalize();

            Files.createDirectories(raiz.resolve("productos"));
            Files.createDirectories(raiz.resolve("evidencias"));
        } catch (IOException e) {
            throw new IllegalStateException(
                    "No se pudo preparar el almacenamiento de archivos.",
                    e);
        }
    }

    public ArchivoResponse guardarProducto(MultipartFile archivo) {
        return guardar(archivo, "productos");
    }

    public ArchivoResponse guardarEvidencia(MultipartFile archivo) {
        return guardar(archivo, "evidencias");
    }

    private ArchivoResponse guardar(
            MultipartFile archivo,
            String carpeta) {

        validar(archivo);

        String tipoContenido = archivo.getContentType();
        String extension = EXTENSIONES.get(tipoContenido);
        String nombreGenerado = UUID.randomUUID() + extension;

        Path directorioDestino = raiz.resolve(carpeta).normalize();
        Path destino = directorioDestino.resolve(nombreGenerado).normalize();

        if (!destino.startsWith(directorioDestino)) {
            throw new ReglaNegocioException(
                    null,
                    "La ruta del archivo no es válida.");
        }

        try (var entrada = archivo.getInputStream()) {
            Files.copy(
                    entrada,
                    destino,
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ReglaNegocioException(
                    null,
                    "No se pudo guardar el archivo.");
        }

        return new ArchivoResponse(
                "/archivos/" + carpeta + "/" + nombreGenerado,
                archivo.getOriginalFilename(),
                tipoContenido,
                archivo.getSize());
    }

    private static void validar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ReglaNegocioException(
                    null,
                    "Selecciona una imagen.");
        }

        if (archivo.getSize() > TAMANIO_MAXIMO) {
            throw new ReglaNegocioException(
                    null,
                    "La imagen no puede superar los 5 MB.");
        }

        if (!EXTENSIONES.containsKey(archivo.getContentType())) {
            throw new ReglaNegocioException(
                    null,
                    "Solo se permiten imágenes JPG, PNG o WEBP.");
        }
    }
}