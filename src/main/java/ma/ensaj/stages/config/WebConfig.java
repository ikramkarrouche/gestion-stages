package ma.ensaj.stages.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // Les fichiers de gestion-stages/uploads/ deviennent accessibles à l'adresse /uploads/...
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String chemin = Paths.get("uploads").toAbsolutePath().normalize().toUri().toString();
        if (!chemin.endsWith("/")) {
            chemin = chemin + "/";
        }
        registry.addResourceHandler("/uploads/**").addResourceLocations(chemin);
    }
}