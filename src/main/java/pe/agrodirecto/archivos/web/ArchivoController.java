package pe.agrodirecto.archivos.web;

import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import pe.agrodirecto.archivos.servicio.ArchivoService;
import pe.agrodirecto.usuarios.dominio.Rol;
import pe.agrodirecto.usuarios.servicio.UsuarioActualService;

@RestController
@RequiredArgsConstructor
public class ArchivoController {

    private final ArchivoService archivos;
    private final UsuarioActualService usuarioActual;

    /** POST /api/archivos (multipart: archivo + proposito). Las fotos de producto solo las suben quienes publican. */
    @PostMapping(value = "/api/archivos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ArchivoResponse subir(@AuthenticationPrincipal Jwt jwt,
            @RequestPart("archivo") MultipartFile archivo,
            @RequestParam("proposito") PropositoArchivo proposito) {
        if (proposito == PropositoArchivo.PRODUCTO) {
            usuarioActual.exigirRol(jwt, Rol.PRODUCTOR, Rol.AGENTE, Rol.ADMINISTRADOR);
            return archivos.guardarProducto(archivo);
        }
        usuarioActual.obtener(jwt);
        return archivos.guardarEvidencia(archivo);
    }
}
