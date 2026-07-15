package com.buildhub.backend.service;

import com.buildhub.backend.config.StorageProperties;
import com.buildhub.backend.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

/**
 * Stockage sur le disque local du serveur. Implementation par defaut,
 * pratique en developpement mais non recommandee telle quelle en production
 * (pas de redondance, ne scale pas horizontalement) : voir S3FileStorageService.
 */
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "buildhub.storage", name = "type", havingValue = "local", matchIfMissing = true)
public class LocalFileStorageService implements StorageService {

    private final StorageProperties storageProperties;

    @Override
    public StoredFile store(MultipartFile file, String namespace) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Le fichier depose est vide ou absent");
        }
        try {
            Path root = Paths.get(storageProperties.location(), namespace);
            Files.createDirectories(root);

            String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "fichier" : file.getOriginalFilename());
            String filename = UUID.randomUUID() + "_" + original;
            Path target = root.resolve(filename);
            Files.copy(file.getInputStream(), target);

            String hash = sha256(file.getBytes());
            return new StoredFile(target.toString(), hash, file.getSize());
        } catch (IOException e) {
            throw new BadRequestException("Echec de l'enregistrement du fichier : " + e.getMessage());
        }
    }

    @Override
    public InputStream load(String cheminStockage) {
        try {
            return Files.newInputStream(Paths.get(cheminStockage));
        } catch (IOException e) {
            throw new BadRequestException("Fichier introuvable sur le disque : " + cheminStockage);
        }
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
