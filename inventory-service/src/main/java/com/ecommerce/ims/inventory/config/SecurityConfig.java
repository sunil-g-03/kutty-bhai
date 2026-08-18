package com.ecommerce.ims.inventory.config;

import com.ecommerce.ims.inventory.filter.JwtAuthFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // 1. Public Endpoints (Swagger Docs)
                        .requestMatchers(
                                "/v3/api-docs", 
                                "/v3/api-docs/**", 
                                "/swagger-ui/**", 
                                "/swagger-ui.html",
                                "/actuator/**" 
                        ).permitAll()
                        
                        // 2. USER & ADMIN Endpoints (Read & Deduct)
                        .requestMatchers(HttpMethod.GET, "/api/inventory/item/**").hasAnyAuthority("ROLE_USER", "ROLE_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/inventory/deduct/**").hasAnyAuthority("ROLE_USER", "ROLE_ADMIN")
                        
                        // 3. ADMIN ONLY Endpoints (Create & Delete)
                        .requestMatchers(HttpMethod.POST, "/api/inventory").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/inventory/item/**").hasAuthority("ROLE_ADMIN")
                        
                        // Anything else must be authenticated at minimum
                        .anyRequest().authenticated()
                )
                // Ensure the session is stateless since we are using JWTs
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Handle 401 and 403 errors with clean JSON responses
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json");
                            response.getWriter().write("{\"error\": \"Unauthorized\", \"message\": \"Access Denied: Valid JWT required.\"}");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType("application/json");
                            response.getWriter().write("{\"error\": \"Forbidden\", \"message\": \"Access Denied: You do not have the required ADMIN permissions for this action.\"}");
                        })
                )
                // Add our custom JWT filter before the standard authentication filter
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}