package com.clean.code.architecture.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Getter
@Setter
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Jwt jwt = new Jwt();
    private RateLimit rateLimit = new RateLimit();
    private Security security = new Security();

    @Getter @Setter
    public static class Jwt {
        private String secret = "dGhpcyBpcyBhIHZlcnkgbG9uZyBzZWNyZXQga2V5IHRoYXQgaXMgYXQgbGVhc3QgMjU2IGJpdHM=";
        private long accessTokenExpiryMs = 900_000L;
        private long refreshTokenExpiryMs = 604_800_000L;
    }

    @Getter @Setter
    public static class RateLimit {
        private boolean enabled = true;
        private int loginMaxAttempts = 5;
        private int loginWindowSeconds = 60;
        private int globalRequestsPerMinute = 200;
    }

    @Getter @Setter
    public static class Security {
        private List<String> allowedOrigins = List.of("http://localhost:3000", "http://localhost:4200");
        private List<String> publicPaths = List.of(
                "/api/v1/auth/login",
                "/api/v1/auth/register",
                "/api/v1/auth/refresh",
                "/actuator/health"
        );
    }
}
