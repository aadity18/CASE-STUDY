package com.hms.config;

import com.hms.filter.JwtAuthenticationFilter;

import reactor.core.publisher.Mono;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter) {
        http
            .authorizeExchange(exchanges -> exchanges
                .pathMatchers("/auth/login").permitAll()
                .pathMatchers("/auth/register").permitAll()
                .pathMatchers("/api/reservations/**").hasAnyRole("OWNER", "MANAGER", "RECEPTIONIST")
                .pathMatchers("/api/guests/**").hasAnyRole("OWNER", "MANAGER", "RECEPTIONIST")
                .pathMatchers("/api/rooms/**").hasAnyRole("OWNER", "MANAGER")
                .pathMatchers("/api/payments/**").hasAnyRole("OWNER", "MANAGER", "RECEPTIONIST")
                .pathMatchers("/api/bill/**").hasAnyRole("OWNER", "MANAGER", "RECEPTIONIST")
                .pathMatchers("/api/staff/**").hasAnyRole("OWNER", "MANAGER")

                .anyExchange().authenticated()
            )
            .httpBasic(httpBasic -> httpBasic.disable())
            .httpBasic(httpBasic -> httpBasic.authenticationEntryPoint((exchange, ex) -> {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap("Unauthorized".getBytes())));
            }))
            .formLogin().disable()
            .csrf().disable()
            .addFilterAt(jwtAuthenticationFilter, SecurityWebFiltersOrder.AUTHENTICATION);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}