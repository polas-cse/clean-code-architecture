package com.clean.code.architecture.security;

import com.clean.code.architecture.config.AppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

/**
 * Reactive JWT authentication filter.
 *
 * Flow:
 *   1. Extract Bearer token from Authorization header
 *   2. Validate and parse claims
 *   3. Build Authentication and store in ReactiveSecurityContextHolder
 *   4. Always call chain.filter() — authorization is handled by SecurityConfig
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements WebFilter {

    private static final String BEARER_PREFIX = "Bearer ";
    private final JwtService jwtService;
    private final AppProperties appProperties;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String path = exchange.getRequest().getPath().value();

        // Skip public paths — no token needed
        boolean isPublic = appProperties.getSecurity().getPublicPaths().stream()
                .anyMatch(pattern -> pathMatcher.match(pattern, path));
        if (isPublic) {
            return chain.filter(exchange);
        }

        String token = extractToken(exchange);
        if (!StringUtils.hasText(token)) {
            return chain.filter(exchange);
        }

        try {
            Claims claims = jwtService.validateAndParseClaims(token);

            // Only ACCESS tokens can authenticate requests
            if (!jwtService.isAccessToken(claims)) {
                log.warn("Refresh token used for authentication — rejected");
                return chain.filter(exchange);
            }

            Authentication auth = jwtService.getAuthentication(claims);
            log.debug("Authenticated user: {} with role: {}",
                    auth.getName(), auth.getAuthorities());

            return chain.filter(exchange)
                    .contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth));

        } catch (ExpiredJwtException ex) {
            log.debug("JWT expired for path: {}", path);
            // Let Spring Security handle 401 — don't set auth
            return chain.filter(exchange);
        } catch (JwtException ex) {
            log.warn("Invalid JWT on path {}: {}", path, ex.getMessage());
            return chain.filter(exchange);
        }
    }

    private String extractToken(ServerWebExchange exchange) {
        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        if (StringUtils.hasText(authHeader) && authHeader.startsWith(BEARER_PREFIX)) {
            return authHeader.substring(BEARER_PREFIX.length()).trim();
        }
        return null;
    }
}
