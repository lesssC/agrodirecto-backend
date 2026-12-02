package pe.agrodirecto.archivos.servicio;

import java.io.IOException;

import org.springframework.web.multipart.MultipartFile;

import pe.agrodirecto.archivos.web.ArchivoResponse;

public interface AlmacenArchivos {

    ArchivoResponse guardar(MultipartFile archivo, String carpeta, String extension) throws IOException;
}
