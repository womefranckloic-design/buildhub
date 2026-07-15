package com.buildhub.backend.service;

import com.buildhub.backend.config.StorageProperties;
import com.buildhub.backend.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

/**
 * Stockage sur un service compatible S3 (MinIO en developpement/auto-heberge,
 * ou un bucket cloud en production). Recommande pour un vrai deploiement :
 * decouple le stockage des fichiers du serveur applicatif, ce qui permet de
 * scaler horizontalement le backend sans se soucier de la persistance des
 * fichiers deposes. Active via buildhub.storage.type=s3.
 */
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "buildhub.storage", name = "type", havingValue = "s3")
public class S3FileStorageService implements StorageService {

    private final StorageProperties storageProperties;
    private S3Client client;

    private S3Client client() {
        if (client == null) {
            StorageProperties.S3 s3 = storageProperties.s3();
            client = S3Client.builder()
                    .endpointOverride(URI.create(s3.endpoint()))
                    .region(Region.of(s3.region() != null ? s3.region() : "us-east-1"))
                    .credentialsProvider(StaticCredentialsProvider.create(
                            AwsBasicCredentials.create(s3.accessKey(), s3.secretKey())))
                    // MinIO et la plupart des services S3 auto-heberges exigent le path-style
                    .forcePathStyle(true)
                    .build();
        }
        return client;
    }

    private String bucketName() {
        return storageProperties.s3().bucket();
    }

    @Override
    public StoredFile store(MultipartFile file, String namespace) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Le fichier depose est vide ou absent");
        }
        try {
            byte[] contenu = file.getBytes();
            String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "fichier" : file.getOriginalFilename());
            String cle = namespace + "/" + UUID.randomUUID() + "_" + original;

            client().putObject(
                    PutObjectRequest.builder()
                            .bucket(bucketName())
                            .key(cle)
                            .contentType(file.getContentType())
                            .build(),
                    RequestBody.fromBytes(contenu));

            String hash = sha256(contenu);
            return new StoredFile(cle, hash, file.getSize());
        } catch (IOException e) {
            throw new BadRequestException("Echec de l'enregistrement du fichier sur S3 : " + e.getMessage());
        }
    }

    @Override
    public InputStream load(String cheminStockage) {
        return client().getObject(GetObjectRequest.builder()
                .bucket(bucketName())
                .key(cheminStockage)
                .build());
    }

    private String sha256(byte[] content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(content);
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algorithme SHA-256 indisponible", e);
        }
    }
}
