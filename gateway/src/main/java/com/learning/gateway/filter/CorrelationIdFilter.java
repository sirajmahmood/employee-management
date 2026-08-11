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
 * Assigns every request an X-Request-Id (unless the client sent one),
 * forwards it to the backend, returns it to the client, and writes an
 * access log line with method, path, status and duration.
 *
 * Runs first (HIGHEST_PRECEDENCE) so all later filters and the backend
 * see the correlation ID.
 */
@Slf4j
@Component
public class CorrelationIdFilter implements GlobalFilter, Ordered {

    public static final String HEADER = "X-Request-Id";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String requestId = exchange.getRequest().getHeaders().getFirst(HEADER);
        if (requestId == null || requestId.isBlank()) {
            requestId = UUID.randomUUID().toString();
        }
        final String id = requestId;
        final long start = System.currentTimeMillis();

        ServerHttpRequest mutated = exchange.getRequest().mutate()
                .header(HEADER, id)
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
