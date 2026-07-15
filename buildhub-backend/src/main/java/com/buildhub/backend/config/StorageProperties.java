package com.buildhub.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "buildhub.storage")
public record StorageProperties(String type, String location, S3 s3) {

    /** type: "local" (par defaut) ou "s3" (compatible MinIO / tout endpoint S3). */
    public record S3(String endpoint, String region, String bucket, String accessKey, String secretKey) {
    }
}
