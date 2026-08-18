package com.ecommerce.ims.item.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .addServersItem(new Server().url("/")) // Keeps the relative routing fix for the Gateway!
                .info(new Info()
                        .title("Item Service Catalog API")
                        .version("1.0.0")
                        .description("API endpoints for managing the product catalog.")
                        .contact(new Contact()
                                .name("IMS Architecture Team")
                                .email("architecture@ecommerce.com")))
                // 1. Tell Swagger that every endpoint in this service requires security
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                // 2. Define the exact format of the Security (Bearer JWT)
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName, new SecurityScheme()
                                .name(securitySchemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}