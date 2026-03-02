package com.pagarcontas.contas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Desabilita CSRF para API REST
                .csrf(csrf -> csrf.disable())

                // Configura autorização de endpoints
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/contas/**").authenticated()
                        .anyRequest().permitAll()
                )

                // Autenticação Básica (user/senha)
                .httpBasic(basic -> {})

                // API é stateless (sem sessão)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                org.springframework.security.config.http.SessionCreationPolicy.STATELESS
                        )
                );

        return http.build();
    }
}