package com.learning.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.client.oidc.web.server.logout.OidcClientInitiatedServerLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ReactiveClientRegistrationRepository;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.HttpStatusServerEntryPoint;
import org.springframework.security.web.server.authentication.RedirectServerAuthenticationSuccessHandler;
import org.springframework.security.web.server.authentication.logout.ServerLogoutSuccessHandler;

/**
 * Reactive (WebFlux) security for the gateway — OAuth2 LOGIN (Authorization
 * Code) flow against Auth0.
 *
 * The gateway is the OAuth2 CLIENT and the edge the SPA talks to:
 *   • Browser hits /oauth2/authorization/auth0 → Spring 302s to Auth0.
 *   • Auth0 calls back /login/oauth2/code/auth0 → Spring creates a session,
 *     sets a session cookie, and redirects to the SPA.
 *   • Subsequent /api/** calls carry the session cookie; the gateway forwards
 *     the verified identity + shared secret to the backend.
 *
 * Unauthenticated /api/** XHR calls get 401 (NOT a 302) via the entry point —
 * the SPA detects 401 and does a full-page nav to /oauth2/authorization/auth0.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Value("${app.frontend-url:http://localhost:4200}")
    private String frontendUrl;

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(
            ServerHttpSecurity http,
            ReactiveClientRegistrationRepository clientRegistrationRepository) {
        http
            // SPA + session cookie API. CSRF disabled for simplicity (as in the
            // reference project); for production enable CookieServerCsrfTokenRepository
            // so the SPA echoes the token in X-XSRF-TOKEN.
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .cors(cors -> {})
            .authorizeExchange(ex -> ex
                .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // Public: login state probe, the OAuth2 endpoints, health.
                .pathMatchers("/me", "/oauth2/**", "/login/**", "/logout", "/actuator/**").permitAll()
                .pathMatchers("/api/**").authenticated()
                .anyExchange().permitAll()
            )
            .oauth2Login(oauth2 -> oauth2
                .authenticationSuccessHandler(new RedirectServerAuthenticationSuccessHandler(frontendUrl)))
            // 401 (not 302) for unauthenticated XHR — the SPA handles the redirect.
            .exceptionHandling(e -> e
                .authenticationEntryPoint(new HttpStatusServerEntryPoint(HttpStatus.UNAUTHORIZED)))
            // Local logout + RP-initiated logout at Auth0, then back to the SPA.
            .logout(logout -> logout
                .logoutSuccessHandler(oidcLogoutSuccessHandler(clientRegistrationRepository)));
        return http.build();
    }

    private ServerLogoutSuccessHandler oidcLogoutSuccessHandler(
            ReactiveClientRegistrationRepository clientRegistrationRepository) {
        OidcClientInitiatedServerLogoutSuccessHandler handler =
                new OidcClientInitiatedServerLogoutSuccessHandler(clientRegistrationRepository);
        handler.setPostLogoutRedirectUri(frontendUrl);
        return handler;
    }
}
