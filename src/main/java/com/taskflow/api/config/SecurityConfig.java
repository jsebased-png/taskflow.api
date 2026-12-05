package com.taskflow.api.config;

import com.taskflow.api.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    @ConfigurationProperties(prefix = "taskflow.security.cors")
    public CorsConfiguration corsProperties() {
        return new CorsConfiguration();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(CorsConfiguration corsProperties) {
        corsProperties.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        corsProperties.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "Origin"));
        corsProperties.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsProperties);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            CorsConfigurationSource corsConfigurationSource
    ) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/v1/auth/**",
                                "/api/v1/health/**",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/error"
                        )
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/stats", "/api/v1/stats/**")
                        .hasAnyRole("DEV", "ADMIN")
                        .requestMatchers(HttpMethod.GET,
                                "/api/v1/categories", "/api/v1/categories/**")
                        .hasAnyRole("USER", "DEV", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/tasks", "/api/v1/tasks/**")
                        .hasAnyRole("DEV", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/tasks", "/api/v1/tasks/**")
                        .hasAnyRole("DEV", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/tasks", "/api/v1/tasks/**")
                        .hasAnyRole("DEV", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/tasks", "/api/v1/tasks/**")
                        .hasAnyRole("DEV", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE,
                                "/api/v1/tasks", "/api/v1/tasks/**",
                                "/api/v1/categories", "/api/v1/categories/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/categories", "/api/v1/categories/**")
                        .hasRole("ADMIN")
                        .anyRequest().hasAnyRole("USER", "DEV", "ADMIN")
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) ->
                                writeError(response, HttpStatus.UNAUTHORIZED, "No autenticado",
                                        "Token JWT ausente, inválido o expirado.", request.getRequestURI()))
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                writeError(response, HttpStatus.FORBIDDEN, "Acceso denegado",
                                        "No tienes permisos para acceder a este recurso.", request.getRequestURI()))
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /** Mismo contrato JSON que ErrorResponseDTO, escrito a mano porque el filtro corre antes de Spring MVC. */
    private static void writeError(HttpServletResponse response, HttpStatus status, String error,
                                   String message, String path) throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"status\":" + status.value()
                + ",\"error\":\"" + escape(error)
                + "\",\"message\":\"" + escape(message)
                + "\",\"path\":\"" + escape(path)
                + "\",\"timestamp\":\"" + LocalDateTime.now() + "\"}");
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
