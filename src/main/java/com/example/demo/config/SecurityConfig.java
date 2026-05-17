package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.demo.security.JwtFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    	
    	
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/users/signup", "/users/login", "/users/refresh", "/login-page","/css/**","/js/**",
                        "/favicon.ico", "/board",  "/board-detail/**", "/error", "/**/*.html").permitAll()
                .requestMatchers(HttpMethod.GET, "/board/*").permitAll()
                .requestMatchers("/board/download/**").permitAll()
                .requestMatchers("/comments/**").permitAll()
                .requestMatchers("/posts/**").permitAll()
                .requestMatchers("/users/admin/**").hasRole("ADMIN")
                .requestMatchers("/users/users/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/board/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/board/**").authenticated()                 
                .anyRequest().authenticated()
            ).addFilterBefore(new JwtFilter(),
                    UsernamePasswordAuthenticationFilter.class); //SecurityConfig에 필터 연결

        return http.build();
    }
}
