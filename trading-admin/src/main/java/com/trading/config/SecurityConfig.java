package com.trading.config;

import com.trading.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/auth/**").permitAll()
                .requestMatchers("/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .requestMatchers("/uploads/**").permitAll()
                // 询价单接口权限
                .requestMatchers(HttpMethod.POST, "/api/v1/rfq").hasRole("BUYER")
                .requestMatchers(HttpMethod.PUT, "/api/v1/rfq/**").hasRole("BUYER")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/rfq/**").hasRole("BUYER")
                .requestMatchers("/api/v1/rfq/my").hasRole("BUYER")
                .requestMatchers("/api/v1/rfq/received").hasRole("SELLER")
                .requestMatchers("/api/v1/rfq/*/send").hasRole("BUYER")
                .requestMatchers("/api/v1/rfq/*/cancel").hasRole("BUYER")
                .requestMatchers("/api/v1/rfq/*/quotes").hasRole("BUYER")
                // 报价单接口权限
                .requestMatchers(HttpMethod.POST, "/api/v1/rfq/*/quote").hasRole("SELLER")
                .requestMatchers(HttpMethod.POST, "/api/v1/quote/proactive").hasRole("SELLER")
                .requestMatchers("/api/v1/quote/my").hasRole("SELLER")
                .requestMatchers(HttpMethod.PUT, "/api/v1/quote/**").hasRole("SELLER")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/quote/**").hasRole("SELLER")
                .requestMatchers("/api/v1/quote/*/send").hasRole("SELLER")
                .requestMatchers("/api/v1/quote/*/accept").hasRole("BUYER")
                .requestMatchers("/api/v1/quote/*/reject").hasRole("BUYER")
                // 公共接口
                .requestMatchers("/api/v1/file/upload").authenticated()
                .requestMatchers("/api/v1/**").authenticated()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
