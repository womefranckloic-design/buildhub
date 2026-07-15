package com.buildhub.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "buildhub.jwt")
public record JwtProperties(String secret, long expirationMs) {
}
