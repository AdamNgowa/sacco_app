package com.sacco.shared.config;

import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

// Decides which browser origins may read our API responses.
// The allowed origins come from app.cors.allowed-origins. When it is not set,
// no other origin is allowed, so a new environment starts closed.
@Configuration
public class CorsConfig {

    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins:}") List<String> allowedOrigins) {
        // CorsConfiguration is the rule book
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));

        // Content-Type is needed for JSON bodies, Authorization for the Phase 2 login token.
        config.setAllowedHeaders(List.of("Content-Type", "Authorization", "Accept"));
        // Let a browser remember a preflight answer for an hour.
        config.setMaxAge(Duration.ofHours(1));

        // UrlBasedCorsConfigurationSource attaches the rule book to URL patterns
        // "/**" means every path
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    // The filter that applies the rules above to every request.
    // CorsFilter is the door man that checks every Origin header against the rulebook
    @Bean
    CorsFilter corsFilter(CorsConfigurationSource corsConfigurationSource) {
        return new CorsFilter(corsConfigurationSource);
    }
}
