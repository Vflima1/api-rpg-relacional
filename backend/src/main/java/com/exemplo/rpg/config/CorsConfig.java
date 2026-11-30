package com.exemplo.rpg.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * O frontend e uma aplicacao separada (outra porta, ou ate file://), entao o navegador
 * exige CORS. PUT e DELETE disparam "preflight" (OPTIONS), por isso os metodos sao listados.
 * Projeto academico, sem credenciais/cookies: qualquer origem e aceita.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("Location")
                .maxAge(3600);
    }
}
