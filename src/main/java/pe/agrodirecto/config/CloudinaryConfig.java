package pe.agrodirecto.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

@Configuration
@ConditionalOnProperty(name = "agrodirecto.archivos.tipo", havingValue = "cloudinary")
public class CloudinaryConfig {

    @Bean
    Cloudinary cloudinary(
            @Value("${agrodirecto.archivos.cloudinary.cloud-name}") String cloudName,
            @Value("${agrodirecto.archivos.cloudinary.api-key}") String apiKey,
            @Value("${agrodirecto.archivos.cloudinary.api-secret}") String apiSecret) {
        if (cloudName.isBlank() || apiKey.isBlank() || apiSecret.isBlank()) {
            throw new IllegalStateException("Faltan las credenciales de Cloudinary.");
        }
        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true));
    }
}
