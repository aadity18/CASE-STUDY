package com.hms.filter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.hms.util.JwtUtil;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    private final JwtUtil jwtUtil;

    public AuthenticationFilter(JwtUtil jwtUtil) {
        super(Config.class);
        this.jwtUtil = jwtUtil;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            if (!isSecured(exchange)) {
                return chain.filter(exchange);
            }

            String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new RuntimeException("Missing or invalid Authorization header");
            }

            String token = authHeader.substring(7);
            String role = jwtUtil.validateAndExtractRole(token);
            String path = exchange.getRequest().getURI().getPath();

            if (!hasPermissionForRole(path, role)) {
                throw new RuntimeException("Unauthorized access: Insufficient permissions");
            }

            return chain.filter(exchange);
        };
    }

    private boolean isSecured(ServerWebExchange exchange) {
        String path = exchange.getRequest().getURI().getPath();
        return !path.startsWith("/auth/**");
    }

    private boolean hasPermissionForRole(String path, String role) {
        Map<String, Set<String>> permissions = new HashMap<>();
       // permissions.put("/auth/register", Set.of("OWNER"));
        permissions.put("/api/reservations", Set.of("OWNER", "MANAGER", "RECEPTIONIST"));
        permissions.put("/api/guests", Set.of("OWNER", "MANAGER", "RECEPTIONIST"));
        permissions.put("/api/rooms", Set.of("OWNER", "MANAGER", "RECEPTIONIST")); // Added RECEPTIONIST
        permissions.put("/api/payments", Set.of("OWNER", "MANAGER", "RECEPTIONIST"));
        permissions.put("/api/bills", Set.of("OWNER", "MANAGER", "RECEPTIONIST"));
        permissions.put("/api/staff", Set.of("OWNER", "MANAGER"));

        for (Map.Entry<String, Set<String>> entry : permissions.entrySet()) {
            if (path.startsWith(entry.getKey())) {
                return entry.getValue().contains(role);
            }
        }

        return false;
    }

    public static class Config {
    }
}