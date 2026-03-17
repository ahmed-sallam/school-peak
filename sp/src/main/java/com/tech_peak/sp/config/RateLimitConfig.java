package com.tech_peak.sp.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "rate-limit")
@Getter
@Setter
public class RateLimitConfig {

    private int requestsPerMinute = 60;
    private int requestsPerHour = 1000;
    private int burstCapacity = 10;
    
    private Map<String, RateLimitRule> endpoints = new HashMap<>();

    @Getter
    @Setter
    public static class RateLimitRule {
        private int requestsPerMinute;
        private int requestsPerHour;
    }
}
