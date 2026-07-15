package com.buildhub.backend.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * Abstraction du stockage des fichiers deposes (plans, documents techniques).
 * Deux implementations : disque local (par defaut, pratique en developpement)
 * et S3 / MinIO (recommande en production, voir buildhub.storage.type=s3).
 */
public interface StorageService {

    record StoredFile(String cheminStockage, String hash, long tailleOctets) {}

    StoredFile store(MultipartFile file, String namespace);

    InputStream load(String cheminStockage);
}
