package pe.agrodirecto.archivos.servicio;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import pe.agrodirecto.archivos.web.ArchivoResponse;

@Component
@ConditionalOnProperty(name = "agrodirecto.archivos.tipo", havingValue = "cloudinary")
public class AlmacenCloudinary implements AlmacenArchivos {

    private static final String CARPETA_RAIZ = "agrodirecto";
    private final Cloudinary cloudinary;

    public AlmacenCloudinary(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    @Override
    public ArchivoResponse guardar(MultipartFile archivo, String carpeta, String extension) throws IOException {
        boolean evidencia = "evidencias".equals(carpeta);
        String publicId = CARPETA_RAIZ + "/" + carpeta + "/" + UUID.randomUUID();
        Map<?, ?> resultado = cloudinary.uploader().upload(archivo.getBytes(), ObjectUtils.asMap(
                "public_id", publicId,
                "resource_type", "image",
                "type", evidencia ? "authenticated" : "upload",
                "overwrite", false));

        String url = evidencia
                ? urlFirmada(publicId, String.valueOf(resultado.get("format")))
                : String.valueOf(resultado.get("secure_url"));
        return new ArchivoResponse(url, archivo.getOriginalFilename(), archivo.getContentType(), archivo.getSize());
    }

    private String urlFirmada(String publicId, String formato) {
        return cloudinary.url()
                .secure(true)
                .resourceType("image")
                .type("authenticated")
                .signed(true)
                .generate(publicId + "." + formato);
    }
}
