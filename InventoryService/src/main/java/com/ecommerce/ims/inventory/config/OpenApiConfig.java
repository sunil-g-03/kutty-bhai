package com.ecommerce.ims.inventory.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

/**
 * Configuration class to set up OpenAPI/Swagger documentation 
 * for the Inventory Service API.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Configures the global OpenAPI bean with custom metadata for inventory endpoints.
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Inventory Service API")
                        .version("1.0.0")
                        .description("API endpoints for managing item stock, warehouse locations, and deductions.")
                        .contact(new Contact()
                                .name("IMS Architecture Team")
                                .email("architecture@ecommerce.com")));
    }
}