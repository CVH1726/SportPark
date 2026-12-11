package com.sportpark.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "sportpark.cors")
/**
 * allowedOrigins: danh sách origin chính xác. allowedOriginPatterns: mẫu origin, ví dụ "http://localhost:[*]"
 * (mọi cổng của localhost) để Live Server đổi cổng (5500, 5501...) không bị chặn CORS.
 */
public record CorsProperties(List<String> allowedOrigins, List<String> allowedOriginPatterns) {
}
