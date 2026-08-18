package com.ecommerce.ims.auth.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .addServersItem(new Server().url("/")) // Keeps the relative routing fix for the Gateway!
                .info(new Info()
                        .title("Authentication Service API")
                        .version("1.0.0")
                        .description("API endpoints for registering new users and generating JWT access tokens.")
                        .contact(new Contact()
                                .name("IMS Architecture Team")
                                .email("architecture@ecommerce.com")));
                
                // Notice we do NOT add the SecurityRequirement here because login/register must be public!
    }
}