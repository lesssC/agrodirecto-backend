package pe.agrodirecto.archivos.web;

import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import pe.agrodirecto.archivos.servicio.ArchivoService;
import pe.agrodirecto.usuarios.servicio.UsuarioActualService;

@RestController
@RequiredArgsConstructor
public class ArchivoController {

    private final ArchivoService archivos;
    private final UsuarioActualService usuarioActual;

    @PostMapping(value = "/api/archivos/productos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ArchivoResponse subirProducto(@AuthenticationPrincipal Jwt jwt,
            @RequestPart("archivo") MultipartFile archivo) {
        usuarioActual.obtener(jwt);
        return archivos.guardarProducto(archivo);
    }

    @PostMapping(value = "/api/archivos/evidencias", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ArchivoResponse subirEvidencia(@AuthenticationPrincipal Jwt jwt,
            @RequestPart("archivo") MultipartFile archivo) {
        usuarioActual.obtener(jwt);
        return archivos.guardarEvidencia(archivo);
    }
}
