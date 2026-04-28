package com.example.hiber123;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers("/persons").permitAll()  // Разрешаем доступ к странице входа
                        .anyRequest().authenticated()  // Остальные запросы требуют аутентификации
                ).formLogin(Customizer.withDefaults());

        return http.build();
    }
}