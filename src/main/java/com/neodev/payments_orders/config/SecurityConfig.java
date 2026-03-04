package com.neodev.payments_orders.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Hola Mundo: Configuración de seguridad temporal.
 *
 * Responsabilidad: Permite acceso a todos los endpoints mientras se desarrollan las APIs.
 * Relación: Será reemplazada por SecurityConfig con JWT + RBAC en la Fase 7.
 * Por qué existe: Evita el login automático de Spring Security durante desarrollo.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll()
            );
        return http.build();
    }
}

