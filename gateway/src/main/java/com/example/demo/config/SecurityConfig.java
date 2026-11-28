
package com.example.demo.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter>
            jwtFilterRegistration(JwtAuthenticationFilter filter) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .httpBasic(basic -> basic.disable())
            .formLogin(form -> form.disable())
            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )
            .authorizeHttpRequests(auth -> auth

                // Public registration and login
                .requestMatchers(
                    "/gateway/auth",
                    "/gateway/auth/**",
                    "/auth",
                    "/auth/**"
                ).permitAll()

                // Public certificate verification
                .requestMatchers(
                    HttpMethod.GET,
                    "/gateway/certificates/verify/**"
                ).permitAll()

                // Only ADMIN can create certificates
                .requestMatchers(
                    HttpMethod.POST,
                    "/gateway/certificates",
                    "/gateway/certificates/**"
                ).hasRole("ADMIN")

                // Only ADMIN can update certificates
                .requestMatchers(
                    HttpMethod.PUT,
                    "/gateway/certificates",
                    "/gateway/certificates/**"
                ).hasRole("ADMIN")

                // Only ADMIN can delete certificates
                .requestMatchers(
                    HttpMethod.DELETE,
                    "/gateway/certificates",
                    "/gateway/certificates/**"
                ).hasRole("ADMIN")

                // All other protected APIs require authentication
                .anyRequest().authenticated()
            )
            .addFilterBefore(
                jwtFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        System.out.println(
                ">>> CUSTOM RBAC SECURITY CONFIGURATION LOADED"
        );

        return http.build();
    }
}
