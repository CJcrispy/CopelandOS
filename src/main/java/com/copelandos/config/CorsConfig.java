package com.copelandos.config;

import com.copelandos.config.properties.CopelandOsProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class CorsConfig {

    private final CopelandOsProperties copelandOsProperties;

    public CorsConfig(CopelandOsProperties copelandOsProperties) {
        this.copelandOsProperties = copelandOsProperties;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        var cors = copelandOsProperties.security().cors();

        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(cors.allowedOrigins());
        configuration.setAllowedMethods(cors.allowedMethods());
        configuration.setAllowedHeaders(cors.allowedHeaders());
        configuration.setAllowCredentials(cors.allowCredentials());

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
