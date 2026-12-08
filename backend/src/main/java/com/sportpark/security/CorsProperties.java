package com.sportpark.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "sportpark.cors")
public record CorsProperties(List<String> allowedOrigins) {
}
