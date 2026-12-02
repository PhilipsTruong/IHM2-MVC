package fr.uga.network.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

/**
 * Configuration Spring MVC :
 *  - sert le dossier local "uploads/" à l'adresse /uploads/**
 *  - active l'intercepteur d'authentification
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;
    private final String dossierUpload;

    public WebConfig(AuthInterceptor authInterceptor, @Value("${app.upload.dir:uploads}") String dossierUpload) {
        this.authInterceptor = authInterceptor;
        this.dossierUpload = dossierUpload;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String emplacement = Paths.get(dossierUpload).toAbsolutePath().normalize().toUri().toString();
        if (!emplacement.endsWith("/")) {
            emplacement += "/";
        }
        registry.addResourceHandler("/uploads/**").addResourceLocations(emplacement);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/login", "/register",
                        "/css/**", "/js/**", "/img/**", "/uploads/**",
                        "/h2-console/**", "/error", "/favicon.ico");
    }
}
