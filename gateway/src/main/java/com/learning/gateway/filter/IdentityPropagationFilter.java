package com.learning.gateway.filter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.stream.Collectors;

/**
 * Propagates the gateway-VERIFIED caller identity to the backend, and ONLY the
 * verified identity.
 *
 *   1. Strips any inbound X-Auth-* / gateway-secret headers a client may have
 *      tried to forge — they must never survive from the outside.
 *   2. For an authenticated (logged-in) request, sets X-Auth-Subject /
 *      X-Auth-Email / X-Auth-Roles from the OIDC session principal, plus the
 *      shared secret header the backend checks. Anonymous requests are
 *      forwarded WITHOUT the secret, so the backend rejects them.
 *
 * Runs after the security web filter chain, so the principal is available.
 */
@Component
public class IdentityPropagationFilter implements GlobalFilter, Ordered {

    public static final String SUBJECT = "X-Auth-Subject";
    public static final String EMAIL   = "X-Auth-Email";
    public static final String ROLES   = "X-Auth-Roles";

    private final String secretHeader;
    private final String sharedSecret;

    public IdentityPropagationFilter(
            @Value("${gateway.backend.secret-header:X-Gateway-Token}") String secretHeader,
            @Value("${gateway.backend.shared-secret}") String sharedSecret) {
        this.secretHeader = secretHeader;
        this.sharedSecret = sharedSecret;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 1) Strip client-supplied identity/trust headers unconditionally.
        ServerHttpRequest stripped = exchange.getRequest().mutate()
                .headers(h -> {
                    h.remove(SUBJECT);
                    h.remove(EMAIL);
                    h.remove(ROLES);
                    h.remove(secretHeader);
                })
                .build();
        ServerWebExchange strippedExchange = exchange.mutate().request(stripped).build();

        // 2) If authenticated, attach verified identity + shared secret.
        return strippedExchange.getPrincipal()
                .filter(OAuth2AuthenticationToken.class::isInstance)
                .cast(OAuth2AuthenticationToken.class)
                .map(auth -> {
                    String roles = auth.getAuthorities().stream()
                            .map(a -> a.getAuthority())
                            .collect(Collectors.joining(","));
                    String subject = auth.getName();
                    String email = null;
                    if (auth.getPrincipal() instanceof OidcUser oidc) {
                        subject = oidc.getSubject();
                        email = oidc.getEmail();
                    }
                    final String subjectFinal = subject;
                    final String emailFinal = email;
                    ServerHttpRequest req = strippedExchange.getRequest().mutate()
                            .headers(h -> {
                                h.set(SUBJECT, subjectFinal);
                                if (emailFinal != null) {
                                    h.set(EMAIL, emailFinal);
                                }
                                h.set(ROLES, roles);
                                h.set(secretHeader, sharedSecret);
                            })
                            .build();
                    return strippedExchange.mutate().request(req).build();
                })
                .defaultIfEmpty(strippedExchange)
                .flatMap(chain::filter);
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 5;
    }
}
