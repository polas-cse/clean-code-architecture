package com.clean.code.architecture.common.filter;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

/**
 * OWASP security headers filter.
 *
 * Applied to every HTTP response. Defends against:
 *  - XSS (Content-Security-Policy, X-XSS-Protection)
 *  - Clickjacking (X-Frame-Options)
 *  - MIME sniffing (X-Content-Type-Options)
 *  - Info leakage (X-Powered-By removed, Referrer-Policy)
 *  - Downgrade attacks (HSTS — enforce HTTPS)
 *  - Spectre (Cross-Origin-Resource-Policy)
 */
@Component
@Order(1)
public class SecurityHeadersFilter implements WebFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        return chain.filter(exchange)
                .doFirst(() -> addSecurityHeaders(exchange));
    }

    private void addSecurityHeaders(ServerWebExchange exchange) {
        var headers = exchange.getResponse().getHeaders();

        // Prevent XSS via inline scripts
        headers.add("Content-Security-Policy",
                "default-src 'self'; " +
                "script-src 'self'; " +
                "style-src 'self' 'unsafe-inline'; " +
                "img-src 'self' data:; " +
                "font-src 'self'; " +
                "connect-src 'self'; " +
                "frame-ancestors 'none'; " +
                "form-action 'self'; " +
                "base-uri 'self'");

        // Never allow framing (clickjacking)
        headers.add("X-Frame-Options", "DENY");

        // Prevent MIME-type sniffing
        headers.add("X-Content-Type-Options", "nosniff");

        // Legacy XSS protection for old browsers
        headers.add("X-XSS-Protection", "1; mode=block");

        // Force HTTPS for 1 year
        headers.add("Strict-Transport-Security",
                "max-age=31536000; includeSubDomains; preload");

        // Don't send referrer to other origins
        headers.add("Referrer-Policy", "strict-origin-when-cross-origin");

        // Restrict cross-origin resource sharing
        headers.add("Cross-Origin-Resource-Policy", "same-origin");

        // Limit browser features
        headers.add("Permissions-Policy",
                "camera=(), microphone=(), geolocation=(), payment=(), " +
                "usb=(), accelerometer=(), gyroscope=()");

        // Remove server fingerprinting headers
        headers.remove("Server");
        headers.remove("X-Powered-By");
        headers.remove("X-Application-Context");
    }
}
