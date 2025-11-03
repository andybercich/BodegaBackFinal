package org.example.Config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {

        // 🔹 CORS general para tu front
        registry.addMapping("/**")
                .allowedOrigins("https://bodegafront.onrender.com")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);

        // 🔹 Webhook de MP
        registry.addMapping("/webhook")
                .allowedOrigins("*")
                .allowedMethods("POST")
                .allowedHeaders("*");
    }
}