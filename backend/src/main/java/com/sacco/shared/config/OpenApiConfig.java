package com.sacco.shared.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Title and description shown at the top of swagger
// Endpoint details come from the controllers themselves
@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI saccoOpenApi() {
        return new OpenAPI()
                .info(
                        new Info()
                                .title("SACCO Platform API")
                                .version("0.0.1")
                                .description("Backend API for SACCO management platform."));
    }
}
