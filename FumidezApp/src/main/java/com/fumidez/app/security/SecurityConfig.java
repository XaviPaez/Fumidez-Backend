package com.fumidez.app.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;


    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        return http

                .csrf(csrf ->
                        csrf.disable()
                )

                .cors(cors -> {
                })

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // =====================================
                        // CORS
                        // =====================================

                        .requestMatchers(
                                HttpMethod.OPTIONS,
                                "/**"
                        ).permitAll()


                        // =====================================
                        // PÚBLICOS
                        // =====================================

                        .requestMatchers(
                                "/usuario/login",
                                "/email/recuperarPassword",
                                "/usuario/recuperarPass",
                                "/usuario/reestablecerContrasenia/**",
                                "/actuator/health"
                        ).permitAll()


                        // =====================================
                        // PORTAL CLIENTE
                        // =====================================

                        .requestMatchers(
                                "/portal-cliente/**"
                        ).hasRole("CLIENTE")


                        // =====================================
                        // MÓDULO FINANCIERO / COMPRAS
                        // =====================================

                        .requestMatchers(
                                "/gastos/compras-productos/**"
                        ).hasRole("ADMIN")


                        // =====================================
                        // RESTO DEL SISTEMA
                        // =====================================

                        .anyRequest()
                        .authenticated()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                .build();
    }


    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value(
                    "${app.cors.allowed-origins:http://localhost:5173,http://localhost:4173}"
            )
            String allowedOrigins
    ) {

        CorsConfiguration config =
                new CorsConfiguration();


        config.setAllowedOrigins(
                Arrays.stream(
                                allowedOrigins.split(",")
                        )
                        .map(String::trim)
                        .filter(s -> !s.isBlank())
                        .toList()
        );


        config.setAllowedMethods(
                List.of(
                        "GET",
                        "POST",
                        "PUT",
                        "PATCH",
                        "DELETE",
                        "OPTIONS"
                )
        );


        config.setAllowedHeaders(
                List.of(
                        "Authorization",
                        "Content-Type",
                        "Accept"
                )
        );


        config.setExposedHeaders(
                List.of(
                        "Location"
                )
        );


        config.setAllowCredentials(
                false
        );


        config.setMaxAge(
                3600L
        );


        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();


        source.registerCorsConfiguration(
                "/**",
                config
        );


        return source;
    }
}