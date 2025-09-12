package com.example.smsapp.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .formLogin().disable()
            .httpBasic().disable()
            .authorizeHttpRequests()
                .requestMatchers(
                    "/",
                    "/index.html",
                    "/admin-login.html",
                    "/admin-register.html",
                    "/assets/**",
                    "/register.html",
                    "/groups.html",
                    "/assign.html",
                    "/message-single.html",
                    "/message-group.html",
                    "/deliveries.html",
                    "/api/**"
                ).permitAll()
                .anyRequest().permitAll();
        return http.build();
    }
}
