package com.learning.employeemanagement.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Enforces the gateway -> backend trust boundary.
 *
 * The backend must only be reachable THROUGH the gateway. The gateway attaches
 * a shared secret header (X-Gateway-Token) to every request it forwards, along
 * with the verified caller identity (X-Auth-*). This filter:
 *
 *   1. Rejects any business-API request that does not carry the correct shared
 *      secret with 401 — so hitting :8080 directly (bypassing the gateway, its
 *      Auth0 JWT check, its rate limiter and CORS) no longer works.
 *   2. Reads the gateway-verified identity into MDC + request attributes so the
 *      rest of the app (logging / auditing) can see WHO made the call.
 *
 * Dev/doc endpoints (actuator, h2-console, swagger) are intentionally exempt so
 * local debugging still works; lock those down separately for production.
 *
 * This design TRUSTS the gateway. For defense-in-depth the backend could also
 * independently validate the original Auth0 JWT (add
 * spring-boot-starter-oauth2-resource-server here too).
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GatewayAuthenticationFilter extends OncePerRequestFilter {

    private static final String TYPE_BASE = "https://api.employee-management.com/problems/";

    /** Paths (relative to context-path /api) not behind the gateway secret. */
    private static final Set<String> EXEMPT_PREFIXES = Set.of(
            "/actuator", "/h2-console", "/swagger-ui", "/v3/api-docs", "/error");

    private final String secretHeader;
    private final String sharedSecret;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public GatewayAuthenticationFilter(
            @Value("${gateway.backend.secret-header:X-Gateway-Token}") String secretHeader,
            @Value("${gateway.backend.shared-secret}") String sharedSecret) {
        this.secretHeader = secretHeader;
        this.sharedSecret = sharedSecret;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return EXEMPT_PREFIXES.stream().anyMatch(path::startsWith);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String provided = request.getHeader(secretHeader);
        if (provided == null || !constantTimeEquals(provided, sharedSecret)) {
            log.warn("Rejected call to {} — missing/invalid gateway secret (direct :8080 access?)",
                    request.getRequestURI());
            writeProblem(request, response);
            return;
        }

        String subject = request.getHeader("X-Auth-Subject");
        String roles = request.getHeader("X-Auth-Roles");
        try {
            if (subject != null) {
                MDC.put("userSub", subject);
                request.setAttribute("authSubject", subject);
            }
            if (roles != null) {
                request.setAttribute("authRoles", roles);
            }
            chain.doFilter(request, response);
        } finally {
            MDC.remove("userSub");
        }
    }

    private void writeProblem(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("type", TYPE_BASE + "gateway-required");
        body.put("title", "Unauthorized");
        body.put("status", 401);
        body.put("detail", "This API must be called through the gateway.");
        body.put("instance", request.getRequestURI());
        body.put("timestamp", Instant.now().toString());
        objectMapper.writeValue(response.getOutputStream(), body);
    }

    /** Length-checked constant-time comparison to avoid timing side-channels. */
    private static boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }
}
