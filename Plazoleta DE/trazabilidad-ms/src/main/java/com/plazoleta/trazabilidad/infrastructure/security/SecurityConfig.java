package com.plazoleta.trazabilidad.infrastructure.security;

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
                        // HU17 - lo llama plazoleta-ms reenviando el token del usuario que cambió el estado
                        .requestMatchers(HttpMethod.POST, "/api/v1/trazabilidad").authenticated()
                        // HU17 - el cliente consulta la trazabilidad de sus pedidos
                        .requestMatchers(HttpMethod.GET, "/api/v1/trazabilidad/pedidos/*").hasRole("CLIENTE")
                        // HU18 - el propietario consulta la eficiencia de su restaurante
                        .requestMatchers(HttpMethod.GET, "/api/v1/trazabilidad/restaurantes/*/eficiencia")
                        .hasRole("PROPIETARIO")
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .addFilterBefore(new JwtAuthFilter(jwtService), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
