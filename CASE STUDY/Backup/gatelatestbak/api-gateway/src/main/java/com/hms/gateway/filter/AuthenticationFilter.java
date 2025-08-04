package com.hms.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.hms.gateway.util.JwtUtil;
import com.hms.gateway.exception.UnauthorizedException;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<Object> {

    private static final String ROLE_OWNER = "OWNER";
    private static final String ROLE_MANAGER = "MANAGER";
    private static final String ROLE_RECEPTIONIST = "RECEPTIONIST";

    private final JwtUtil jwtUtil;

    public AuthenticationFilter(JwtUtil jwtUtil) {
        super(Object.class);
        this.jwtUtil = jwtUtil;
    }

    @Override
    public GatewayFilter apply(Object config) {
        return (exchange, chain) -> {
            if (!isSecured(exchange) || !isSecured2(exchange)) {
                return chain.filter(exchange);
            }

            String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new UnauthorizedException("Missing or invalid Authorization header");
            }

            String token = authHeader.substring(7);
            String role = jwtUtil.validateAndExtractRole(token);
            String path = exchange.getRequest().getURI().getPath();

            if (!hasPermissionForRole(path, role)) {
                throw new UnauthorizedException("Unauthorized access: Insufficient permissions");
            }

            return chain.filter(exchange);
        };
    }

    private boolean isSecured(ServerWebExchange exchange) {
        String path = exchange.getRequest().getURI().getPath();
        return !path.startsWith("/auth/login");
    }

    private boolean isSecured2(ServerWebExchange exchange) {
        String path = exchange.getRequest().getURI().getPath();
        return !path.startsWith("/api/staff/code");
    }

    private boolean hasPermissionForRole(String path, String role) {
        Map<String, Set<String>> permissions = new HashMap<>();
        permissions.put("/auth/register", Set.of(ROLE_OWNER));
        permissions.put("/api/reservations", Set.of(ROLE_OWNER, ROLE_MANAGER, ROLE_RECEPTIONIST));
        permissions.put("/api/guests", Set.of(ROLE_OWNER, ROLE_MANAGER, ROLE_RECEPTIONIST));
        permissions.put("/api/rooms", Set.of(ROLE_OWNER, ROLE_MANAGER, ROLE_RECEPTIONIST));
        permissions.put("/api/payments", Set.of(ROLE_OWNER, ROLE_MANAGER, ROLE_RECEPTIONIST));
        permissions.put("/api/bills", Set.of(ROLE_OWNER, ROLE_MANAGER, ROLE_RECEPTIONIST));
        permissions.put("/api/staff", Set.of(ROLE_OWNER, ROLE_MANAGER));

        for (Map.Entry<String, Set<String>> entry : permissions.entrySet()) {
            if (path.startsWith(entry.getKey())) {
                return entry.getValue().contains(role);
            }
        }

        return false;
    }
}
