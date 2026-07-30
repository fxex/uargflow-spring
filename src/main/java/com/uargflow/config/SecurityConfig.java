package com.uargflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 1. Desactivamos la protección CSRF porque usaremos tokens (JWT)
                .csrf(csrf -> csrf.disable())

                // 2. Desactivamos las páginas por defecto de login y contraseña
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())

                // 3. Configuramos qué rutas son públicas y cuáles privadas
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/google").permitAll() // Esta ruta será pública para que React envíe
                                                                         // el token
                        .anyRequest().authenticated() // Todo el resto de la app requiere estar logueado
                )

                // 4. Le decimos a Spring que no guarde sesiones (usaremos JWT)
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        return http.build();
    }
}