package com.clean.code.architecture.common.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Cyber-attack request sanitization filter.
 *
 * Scans every incoming request for:
 *  - SQL Injection patterns
 *  - XSS payloads (script tags, event handlers, javascript: URIs)
 *  - Path traversal (../, %2e%2e/)
 *  - Command injection (shell metacharacters)
 *  - SSRF attempts (internal IP ranges in parameters)
 *  - Oversized headers and query strings
 *  - Null byte injection
 *
 * On detection: returns 400 Bad Request — never 500 (no info leak).
 */
@Slf4j
@Component
@Order(2)
public class RequestSanitizationFilter implements WebFilter {

    // ========== Attack Patterns ==========

    // SQL Injection: common keywords combined with SQL operators
    private static final Pattern SQL_INJECTION = Pattern.compile(
            "(?i)(('|--|;|/\\*|\\*/|xp_|sp_|0x[0-9a-f]+)" +
            "|(\\b(SELECT|INSERT|UPDATE|DELETE|DROP|CREATE|ALTER|EXEC|EXECUTE|UNION|" +
            "CAST|CONVERT|DECLARE|WAITFOR|SLEEP|BENCHMARK|LOAD_FILE|OUTFILE)" +
            "\\s*[\\(\\s]))",
            Pattern.CASE_INSENSITIVE
    );

    // XSS: script elements, event handlers, dangerous schemes
    private static final Pattern XSS_PATTERN = Pattern.compile(
            "(?i)(<\\s*(script|iframe|object|embed|applet|form|input|button|" +
            "link|meta|base|img|svg|math)[^>]*>|" +
            "javascript\\s*:|vbscript\\s*:|on\\w+\\s*=|" +
            "expression\\s*\\(|eval\\s*\\(|document\\.cookie|" +
            "document\\.write|window\\.location|alert\\s*\\(|" +
            "\\.innerHTML\\s*=|\\.outerHTML\\s*=)",
            Pattern.CASE_INSENSITIVE
    );

    // Path traversal
    private static final Pattern PATH_TRAVERSAL = Pattern.compile(
            "(\\.\\./|\\.\\.\\\\|%2e%2e%2f|%2e%2e/|\\.%2e/|%2e\\./|" +
            "%c0%ae|%c0%2f|%c1%9c)",
            Pattern.CASE_INSENSITIVE
    );

    // Command injection
    private static final Pattern COMMAND_INJECTION = Pattern.compile(
            "[;&|`$\\\\]|\\$\\(|\\$\\{|%60|\\beval\\b|\\bexec\\b|" +
            "\\bsystem\\b|\\bpassthru\\b|\\bpopen\\b",
            Pattern.CASE_INSENSITIVE
    );

    // Null byte injection
    private static final Pattern NULL_BYTE = Pattern.compile("\\x00|%00");

    // SSRF: internal IP ranges in query params
    private static final Pattern SSRF_INTERNAL_IP = Pattern.compile(
            "(?:https?|ftp|file)://(?:localhost|127\\.\\d+\\.\\d+\\.\\d+|" +
            "10\\.\\d+\\.\\d+\\.\\d+|172\\.(?:1[6-9]|2\\d|3[01])\\.\\d+\\.\\d+|" +
            "192\\.168\\.\\d+\\.\\d+|169\\.254\\.\\d+\\.\\d+|::1|0\\.0\\.0\\.0)",
            Pattern.CASE_INSENSITIVE
    );

    // Max lengths to prevent DoS
    private static final int MAX_URL_LENGTH = 2048;
    private static final int MAX_HEADER_VALUE_LENGTH = 8192;
    private static final int MAX_QUERY_PARAM_LENGTH = 1024;

    private static final List<Pattern> ATTACK_PATTERNS = List.of(
            SQL_INJECTION, XSS_PATTERN, PATH_TRAVERSAL,
            COMMAND_INJECTION, NULL_BYTE, SSRF_INTERNAL_IP
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        // 1. Check URL length
        URI uri = request.getURI();
        String fullUri = uri.toString();
        if (fullUri.length() > MAX_URL_LENGTH) {
            log.warn("Oversized URL ({} chars) from {}", fullUri.length(), getClientIp(exchange));
            return rejectRequest(exchange, "URI too long");
        }

        // 2. Check path for traversal
        String path = uri.getPath();
        if (matchesAnyPattern(path, List.of(PATH_TRAVERSAL, NULL_BYTE))) {
            log.warn("Path traversal attempt: {} from {}", path, getClientIp(exchange));
            return rejectRequest(exchange, "Malicious path detected");
        }

        // 3. Check query parameters
        MultiValueMap<String, String> queryParams = request.getQueryParams();
        for (var entry : queryParams.entrySet()) {
            String key = entry.getKey();
            if (key.length() > MAX_QUERY_PARAM_LENGTH) {
                return rejectRequest(exchange, "Query parameter key too long");
            }
            for (String value : entry.getValue()) {
                if (value != null && value.length() > MAX_QUERY_PARAM_LENGTH) {
                    return rejectRequest(exchange, "Query parameter value too long");
                }
                if (isAttackPayload(key) || isAttackPayload(value)) {
                    log.warn("Attack pattern in query param [{}] from {}", key, getClientIp(exchange));
                    return rejectRequest(exchange, "Malicious query parameter");
                }
            }
        }

        // 4. Check suspicious headers
        for (var entry : request.getHeaders().entrySet()) {
            for (String value : entry.getValue()) {
                if (value != null && value.length() > MAX_HEADER_VALUE_LENGTH) {
                    return rejectRequest(exchange, "Header value too large");
                }
                // Check User-Agent and other string headers for injection
                if (isAttackPayload(value)) {
                    log.warn("Attack pattern in header [{}] from {}", entry.getKey(), getClientIp(exchange));
                    return rejectRequest(exchange, "Malicious header value");
                }
            }
        }

        return chain.filter(exchange);
    }

    private boolean isAttackPayload(String value) {
        if (value == null || value.isBlank()) return false;
        return matchesAnyPattern(value, ATTACK_PATTERNS);
    }

    private boolean matchesAnyPattern(String input, List<Pattern> patterns) {
        for (Pattern p : patterns) {
            if (p.matcher(input).find()) {
                return true;
            }
        }
        return false;
    }

    private Mono<Void> rejectRequest(ServerWebExchange exchange, String reason) {
        log.warn("Request rejected — {}: {} {}",
                reason,
                exchange.getRequest().getMethod(),
                exchange.getRequest().getURI());

        exchange.getResponse().setStatusCode(HttpStatus.BAD_REQUEST);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        String body = """
                {"success":false,"errorCode":"SEC_002","message":"Request blocked: potentially malicious content detected"}
                """;
        var buffer = exchange.getResponse().bufferFactory()
                .wrap(body.getBytes(StandardCharsets.UTF_8));
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    private String getClientIp(ServerWebExchange exchange) {
        String xForwardedFor = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            // Take only the first IP (leftmost = original client)
            return xForwardedFor.split(",")[0].trim();
        }
        var remoteAddress = exchange.getRequest().getRemoteAddress();
        return remoteAddress != null ? remoteAddress.getAddress().getHostAddress() : "unknown";
    }
}
