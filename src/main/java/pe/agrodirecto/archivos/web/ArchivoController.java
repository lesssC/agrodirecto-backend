package pe.agrodirecto.archivos.web;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import pe.agrodirecto.archivos.servicio.ArchivoService;

@RestController
@RequiredArgsConstructor
public class ArchivoController {

    private final ArchivoService archivos;

    @PostMapping(
            value = "/api/archivos/productos",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ArchivoResponse subirProducto(
            @RequestPart("archivo") MultipartFile archivo) {

        return archivos.guardarProducto(archivo);
    }

    @PostMapping(
            value = "/api/archivos/evidencias",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ArchivoResponse subirEvidencia(
            @RequestPart("archivo") MultipartFile archivo) {

        return archivos.guardarEvidencia(archivo);
    }
}