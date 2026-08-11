package com.learning.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Simple in-memory fixed-window rate limiter, keyed by client IP.
 *
 * NOTE: for a single-instance learning setup this is fine. In production
 * (multiple gateway instances) use the built-in RequestRateLimiter filter
 * backed by Redis instead.
 *
 * When the limit is exceeded, responds 429 with an RFC 9457 problem+json
 * body — consistent with the backend's error format.
 */
@Slf4j
@Component
public class RateLimitFilter implements GlobalFilter, Ordered {

    private final int capacity;
    private final long windowMillis;

    /** client IP → counter for the current window */
    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    public RateLimitFilter(@Value("${gateway.rate-limit.capacity:50}") int capacity,
                           @Value("${gateway.rate-limit.window-seconds:10}") long windowSeconds) {
        this.capacity = capacity;
        this.windowMillis = windowSeconds * 1000;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String clientIp = resolveClientIp(exchange);
        long now = System.currentTimeMillis();

        Window window = windows.compute(clientIp, (ip, w) ->
                (w == null || now - w.start >= windowMillis) ? new Window(now) : w);

        int count = window.count.incrementAndGet();
        if (count > capacity) {
            log.warn("Rate limit exceeded for {} ({} requests in window)", clientIp, count);
            return tooManyRequests(exchange);
        }
        return chain.filter(exchange);
    }

    private Mono<Void> tooManyRequests(ServerWebExchange exchange) {
        var response = exchange.getResponse();
        response.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        response.getHeaders().setContentType(MediaType.APPLICATION_PROBLEM_JSON);
        response.getHeaders().set("Retry-After", String.valueOf(windowMillis / 1000));

        String body = """
                {
                  "type": "https://api.employee-management.com/problems/rate-limit-exceeded",
                  "title": "Too Many Requests",
                  "status": 429,
                  "detail": "Rate limit exceeded. Try again in %d seconds.",
                  "instance": "%s",
                  "timestamp": "%s"
                }""".formatted(windowMillis / 1000,
                exchange.getRequest().getURI().getPath(),
                Instant.now());

        DataBuffer buffer = response.bufferFactory()
                .wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    private String resolveClientIp(ServerWebExchange exchange) {
        InetSocketAddress remote = exchange.getRequest().getRemoteAddress();
        return remote != null ? remote.getAddress().getHostAddress() : "unknown";
    }

    /** One counting window per client. */
    private static final class Window {
        final long start;
        final AtomicInteger count = new AtomicInteger();

        Window(long start) {
            this.start = start;
        }
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 1; // right after CorrelationIdFilter
    }
}
