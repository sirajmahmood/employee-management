package com.learning.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Assigns every request a server-generated X-Request-Id, forwards it to the
 * backend, returns it to the client, and writes an access log line.
 *
 * SECURITY: the inbound X-Request-Id is treated as UNTRUSTED. We always mint
 * our own id and use only that as the correlation/trace key, so a client can't
 * forge or collide with another request's trace id (log spoofing). If the
 * client did send one, we keep it under the clearly-namespaced, untrusted
 * X-Client-Request-Id header for reference only — never as the trace key.
 *
 * Runs first (HIGHEST_PRECEDENCE) so all later filters and the backend see the
 * correlation id.
 */
@Slf4j
@Component
public class CorrelationIdFilter implements GlobalFilter, Ordered {

    public static final String HEADER = "X-Request-Id";
    public static final String CLIENT_HEADER = "X-Client-Request-Id";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // Never trust an inbound value — always generate our own.
        final String id = UUID.randomUUID().toString();
        final String clientSupplied = exchange.getRequest().getHeaders().getFirst(HEADER);
        final long start = System.currentTimeMillis();

        ServerHttpRequest mutated = exchange.getRequest().mutate()
                .headers(h -> {
                    h.set(HEADER, id);
                    // Preserve (but do not trust) any client-provided id, namespaced.
                    if (clientSupplied != null && !clientSupplied.isBlank()) {
                        h.set(CLIENT_HEADER, clientSupplied);
                    } else {
                        h.remove(CLIENT_HEADER);
                    }
                })
                .build();
        ServerWebExchange mutatedExchange = exchange.mutate().request(mutated).build();
        mutatedExchange.getResponse().getHeaders().set(HEADER, id);

        return chain.filter(mutatedExchange)
                .doFinally(signal -> {
                    long duration = System.currentTimeMillis() - start;
                    var status = mutatedExchange.getResponse().getStatusCode();
                    log.info("[{}] {} {} -> {} ({} ms)",
                            id,
                            mutated.getMethod(),
                            mutated.getURI().getPath(),
                            status != null ? status.value() : "?",
                            duration);
                });
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
