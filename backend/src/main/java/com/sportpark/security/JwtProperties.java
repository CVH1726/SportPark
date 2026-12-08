package com.sportpark.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "sportpark.jwt")
public record JwtProperties(String secret, long accessTokenMinutes, long refreshTokenDays) {
}
