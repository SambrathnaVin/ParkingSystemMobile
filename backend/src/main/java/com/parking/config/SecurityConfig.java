package com.parking.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final RateLimitFilter rateLimitFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                // ZAP DAST finding (Non-Storable Content, 10049): responses lacked
                // explicit cache-control headers. This enables Spring Security's
                // default: Cache-Control: no-cache, no-store, max-age=0, must-revalidate
                // + Pragma: no-cache on every response - prevents sensitive API
                // responses from being cached by browsers/proxies.
                .headers(headers -> headers
                        .cacheControl(cache -> {})
                )
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints (Added OpenAPI/Swagger documentation paths)
                        .requestMatchers(
                                "/api/v1/parking/auth/**",
                                "/v3/api-docs",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        // Admin only
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/parking/users/**").hasRole("ADMIN")

                        // Admin + Operator
                        .requestMatchers("/api/v1/parking/check-in").hasAnyRole("ADMIN", "OPERATOR")
                        .requestMatchers("/api/v1/parking/check-out").hasAnyRole("ADMIN", "OPERATOR")
                        .requestMatchers("/api/v1/parking/records/**").hasAnyRole("ADMIN", "OPERATOR")
                        .requestMatchers("/api/v1/parking/dashboard").hasAnyRole("ADMIN", "OPERATOR")
                        .requestMatchers("/api/v1/parking/slots").hasAnyRole("ADMIN", "OPERATOR", "USER")
                        .requestMatchers("/api/v1/parking/slots/available").hasAnyRole("ADMIN", "OPERATOR", "USER")

                        // Authenticated users
                        .requestMatchers("/api/v1/parking/reservations/**").authenticated()
                        .anyRequest().authenticated())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                // Rate limit runs before auth so floods are dropped early (A2 brute-force).
                .addFilterBefore(rateLimitFilter, JwtAuthFilter.class);

        return http.build();
    }
}