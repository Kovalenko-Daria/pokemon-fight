package ru.kovalenko.pokemon_fight.configs;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS (Cross-Origin Resource Sharing) configuration for the Pokemon Fight application.
 * <p>
 * This class configures access rules for the REST API from browser clients running on
 * different domains/ports. Allows requests from the local frontend (localhost:8080) to
 * all backend endpoints.
 * </p>
 * <p>
 * Configuration includes:
 * <ul>
 *     <li>Allowed origins: {@code http://localhost:8080}, {@code http://127.0.0.1:8080}</li>
 *     <li>Allowed HTTP methods: GET, POST, PUT, DELETE, OPTIONS, PATCH</li>
 *     <li>Allowed headers: all ({@code *})</li>
 *     <li>Credentials support (cookies, authorization headers)</li>
 * </ul>
 * </p>
 *
 * @author da.d.kovalenko
 * @see WebMvcConfigurer
 * @see CorsRegistry
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    /**
     * Registers CORS settings for all application endpoints.
     * <p>
     * Configures cross-origin requests, allowing the frontend on port 8080 to access
     * the backend with credentials (e.g., authorization headers).
     * </p>
     *
     * @param registry CORS registry for mapping registration
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:8080", "http://127.0.0.1:8080")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
