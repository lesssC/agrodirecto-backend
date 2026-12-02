package pe.agrodirecto.config;

import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@ConditionalOnProperty(name = "agrodirecto.archivos.tipo", havingValue = "local", matchIfMissing = true)
public class ArchivosConfig implements WebMvcConfigurer {

    private final Path raiz;

    public ArchivosConfig(@Value("${agrodirecto.archivos.directorio:./uploads}") String directorio) {
        this.raiz = Path.of(directorio).toAbsolutePath().normalize();
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/archivos/productos/**")
                .addResourceLocations(raiz.resolve("productos").toUri().toString());
        registry.addResourceHandler("/archivos/evidencias/**")
                .addResourceLocations(raiz.resolve("evidencias").toUri().toString());
    }
}
