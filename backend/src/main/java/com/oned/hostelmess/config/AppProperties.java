package com.oned.hostelmess.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Strongly typed view of the "app.*" settings in application.properties. */
@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Cors cors, String timezone, Booking booking, Cutoff cutoff, Seed seed) {

    public record Jwt(String secret, long expirationHours) {}

    public record Cors(String allowedOrigins) {}

    public record Booking(int daysAhead) {}

    public record Cutoff(boolean enabled, String breakfast, String lunch, String dinner) {}

    public record Seed(boolean demoData, String adminUsername, String adminPassword) {}
}
