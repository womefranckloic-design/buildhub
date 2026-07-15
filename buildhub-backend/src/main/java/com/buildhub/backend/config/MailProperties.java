package com.buildhub.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "buildhub.mail")
public record MailProperties(String from, boolean active) {
}
