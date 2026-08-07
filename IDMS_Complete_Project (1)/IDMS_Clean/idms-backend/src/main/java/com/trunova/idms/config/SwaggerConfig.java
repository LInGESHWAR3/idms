package com.trunova.idms.config;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.*;
import io.swagger.v3.oas.models.security.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI idmsOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("IDMS REST API")
                .description("Intelligent Document Management System — Trunova Technologies Pvt. Ltd.\n\n" +
                             "**Intern:** Lingeshwar T | Prathyusha Engineering College\n\n" +
                             "Authenticate via POST /api/auth/login → copy the accessToken → click Authorize → paste as `Bearer <token>`")
                .version("1.0.0")
                .contact(new Contact()
                    .name("Trunova Technologies")
                    .email("admin@trunova.com")))
            .addSecurityItem(new SecurityRequirement().addList("BearerAuth"))
            .components(new Components()
                .addSecuritySchemes("BearerAuth", new SecurityScheme()
                    .name("BearerAuth")
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")));
    }
}
