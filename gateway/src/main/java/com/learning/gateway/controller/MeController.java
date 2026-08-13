package com.learning.gateway.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

/**
 * Public endpoint the Angular SPA polls on boot to learn login state.
 * Returns 200 with authenticated=false for anonymous users (rather than 401)
 * so the SPA can render "Log in" without bouncing through an error.
 */
@RestController
public class MeController {

    @GetMapping("/me")
    public Mono<Map<String, Object>> me(@AuthenticationPrincipal OidcUser principal) {
        Map<String, Object> response = new HashMap<>();
        if (principal == null) {
            response.put("authenticated", false);
            return Mono.just(response);
        }
        response.put("authenticated", true);
        response.put("name", principal.getFullName());
        response.put("email", principal.getEmail());
        response.put("picture", principal.getClaimAsString("picture"));
        response.put("subject", principal.getSubject());
        return Mono.just(response);
    }
}
