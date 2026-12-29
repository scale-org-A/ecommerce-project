package com.ecommerce.backend.config;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("E-Commerce Analytics Platform API")
                .description("CSE 214 Final Project - Spring Boot REST API")
                .version("1.0.0"))
            .tags(List.of(
                new Tag().name("Individual").description("Herkese açık ve Individual endpointler"),
                new Tag().name("Corporate").description("Sadece Corporate endpointler"),
                new Tag().name("Admin").description("Sadece Admin endpointler")
            ));
    }
}
