package com.plazoleta.plazoleta.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        // HU 2 - crear restaurante
                        .requestMatchers(HttpMethod.POST, "/api/v1/restaurantes").hasRole("ADMINISTRADOR")                     
                        // HU 9 y 10 - consultas del cliente
                        .requestMatchers(HttpMethod.GET, "/api/v1/restaurantes", "/api/v1/restaurantes/*/platos")
                        .hasRole("CLIENTE")
                        // HU 6 - crear empleados
                        .requestMatchers(HttpMethod.POST, "/api/v1/restaurantes/*/empleados").hasRole("PROPIETARIO")
                        // HU 3, 4 y 7 - gestión de platos
                        .requestMatchers("/api/v1/platos/**").hasRole("PROPIETARIO")
                        .requestMatchers(HttpMethod.GET, "/api/v1/categorias").authenticated()
                        // HU 11 - el cliente hace pedidos
                        .requestMatchers(HttpMethod.POST, "/api/v1/pedidos").hasRole("CLIENTE")
                        // HU 16 - el cliente cancela su pedido (debe ir antes de la regla general de pedidos)
                        .requestMatchers(HttpMethod.PUT, "/api/v1/pedidos/*/cancelar").hasRole("CLIENTE")
                        // HU 12, 13, 14 y 15 - el empleado gestiona pedidos
                        .requestMatchers("/api/v1/pedidos/**").hasRole("EMPLEADO")
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .addFilterBefore(new JwtAuthFilter(jwtService), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
