package com.sce.platform.security;

import io.jsonwebtoken.security.Keys;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfiguration {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    @Bean
    public SecurityFilterChain securityFilterChain(
         HttpSecurity http,
         SceJwtAuthenticationConverter jwtConverter) throws Exception {

        return http
             .csrf(AbstractHttpConfigurer::disable)
             .cors(Customizer.withDefaults())
             // Importante para APIs con JWT: no guardar estado ni cookies de sesión
             .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
             .authorizeHttpRequests(auth -> auth
                  .requestMatchers("/actuator/health", "/api/auth/login", "/api/auth/seleccionar").permitAll()
                  .requestMatchers("/api/platform/**", "/api/tenants", "/api/tenants/**")
                  .hasAnyRole("PLATFORM_ADMIN", "PLATFORM_SUPPORT", "PLATFORM_BILLING")
                  .requestMatchers("/api/**").authenticated()
             )
             .oauth2ResourceServer(oauth2 -> oauth2
                  .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConverter))
             )
             .build();
    }

    @Bean
    public JwtDecoder jwtDecoder(JwtProperties properties) {
        SecretKey key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
        return NimbusJwtDecoder.withSecretKey(key)
             .macAlgorithm(MacAlgorithm.HS512)
             .build();
    }
}