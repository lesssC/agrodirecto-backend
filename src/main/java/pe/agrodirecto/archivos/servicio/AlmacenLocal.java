package pe.agrodirecto.archivos.servicio;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import pe.agrodirecto.archivos.web.ArchivoResponse;
import pe.agrodirecto.compartido.error.ReglaNegocioException;

@Component
@ConditionalOnProperty(name = "agrodirecto.archivos.tipo", havingValue = "local", matchIfMissing = true)
public class AlmacenLocal implements AlmacenArchivos {

    private final Path raiz;

    public AlmacenLocal(@Value("${agrodirecto.archivos.directorio:./uploads}") String directorio) {
        this.raiz = Path.of(directorio).toAbsolutePath().normalize();
    }

    @PostConstruct
    void prepararDirectorios() {
        try {
            Files.createDirectories(raiz.resolve("productos"));
            Files.createDirectories(raiz.resolve("evidencias"));
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo preparar el almacenamiento de archivos.", e);
        }
    }

    @Override
    public ArchivoResponse guardar(MultipartFile archivo, String carpeta, String extension) throws IOException {
        String nombreGenerado = UUID.randomUUID() + extension;
        Path directorioDestino = raiz.resolve(carpeta).normalize();
        Path destino = directorioDestino.resolve(nombreGenerado).normalize();
        if (!destino.startsWith(directorioDestino)) {
            throw new ReglaNegocioException(null, "La ruta del archivo no es valida.");
        }
        // La carpeta puede haberse eliminado mientras la aplicacion estaba encendida.
        Files.createDirectories(directorioDestino);
        try (var entrada = archivo.getInputStream()) {
            Files.copy(entrada, destino, StandardCopyOption.REPLACE_EXISTING);
        }
        return new ArchivoResponse("/archivos/" + carpeta + "/" + nombreGenerado,
                archivo.getOriginalFilename(), archivo.getContentType(), archivo.getSize());
    }
}
