package com.ecommerce.ims.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Explicitly whitelisting exact paths AND wildcard paths for Swagger!
                        .requestMatchers(
                                "/auth/register", 
                                "/auth/token", 
                                "/auth/validate", 
                                "/v3/api-docs",       // Exact match for base JSON
                                "/v3/api-docs/**",    // Wildcard match for nested JSON
                                "/swagger-ui/**",     // Swagger UI resources
                                "/swagger-ui.html",    // Exact match for Swagger HTML
                                "/actuator/**" 
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}