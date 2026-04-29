package com.clean.code.architecture.common.filter;

import com.clean.code.architecture.config.AppProperties;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Token-bucket rate limiter.
 *
 * Two tiers of limiting:
 *  1. Global: max N requests/minute per IP (configurable)
 *  2. Login endpoint: stricter limit to prevent brute-force attacks
 *
 * Uses Caffeine in-memory cache (TTL-based window).
 * For multi-instance deployments, swap with Redis-based counter.
 */
@Slf4j
@Component
@Order(3)
public class RateLimitFilter implements WebFilter {

    private static final String LOGIN_PATH = "/api/v1/auth/login";

    private final AppProperties appProperties;

    // Global rate limit: IP → request counter (resets after 60s)
    private final Cache<String, AtomicInteger> globalRequestCache;

    // Login rate limit: IP → failed attempts (resets after configured window)
    private final Cache<String, AtomicInteger> loginAttemptCache;

    public RateLimitFilter(AppProperties appProperties) {
        this.appProperties = appProperties;

        this.globalRequestCache = Caffeine.newBuilder()
                .expireAfterWrite(60, TimeUnit.SECONDS)
                .maximumSize(50_000)
                .build();

        this.loginAttemptCache = Caffeine.newBuilder()
                .expireAfterWrite(
                        appProperties.getRateLimit().getLoginWindowSeconds(),
                        TimeUnit.SECONDS)
                .maximumSize(10_000)
                .build();
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        if (!appProperties.getRateLimit().isEnabled()) {
            return chain.filter(exchange);
        }

        String clientIp = extractClientIp(exchange);
        String path = exchange.getRequest().getPath().value();

        // ---- Login-specific strict rate limit ----
        if (path.equals(LOGIN_PATH)) {
            int attempts = getAndIncrement(loginAttemptCache, clientIp);
            int maxAttempts = appProperties.getRateLimit().getLoginMaxAttempts();
            if (attempts > maxAttempts) {
                log.warn("Login rate limit exceeded for IP: {} ({} attempts)", clientIp, attempts);
                return rejectTooManyRequests(exchange);
            }
        }

        // ---- Global rate limit ----
        int count = getAndIncrement(globalRequestCache, clientIp);
        int maxPerMinute = appProperties.getRateLimit().getGlobalRequestsPerMinute();
        if (count > maxPerMinute) {
            log.warn("Global rate limit exceeded for IP: {} ({} req/min)", clientIp, count);
            return rejectTooManyRequests(exchange);
        }

        // Add rate limit info headers
        exchange.getResponse().getHeaders().add("X-RateLimit-Limit", String.valueOf(maxPerMinute));
        exchange.getResponse().getHeaders().add("X-RateLimit-Remaining",
                String.valueOf(Math.max(0, maxPerMinute - count)));

        return chain.filter(exchange);
    }

    private int getAndIncrement(Cache<String, AtomicInteger> cache, String key) {
        AtomicInteger counter = cache.get(key, k -> new AtomicInteger(0));
        return counter.incrementAndGet();
    }

    private Mono<Void> rejectTooManyRequests(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        exchange.getResponse().getHeaders().add("Retry-After", "60");

        String body = """
                {"success":false,"errorCode":"SEC_001","message":"Too many requests. Please try again later."}
                """;
        var buffer = exchange.getResponse().bufferFactory()
                .wrap(body.getBytes(StandardCharsets.UTF_8));
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    private String extractClientIp(ServerWebExchange exchange) {
        String xff = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        var remoteAddr = exchange.getRequest().getRemoteAddress();
        return remoteAddr != null ? remoteAddr.getAddress().getHostAddress() : "unknown";
    }
}
