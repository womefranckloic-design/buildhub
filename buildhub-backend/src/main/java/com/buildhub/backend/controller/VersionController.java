package com.buildhub.backend.controller;

import com.buildhub.backend.dto.version.VersionResponse;
import com.buildhub.backend.service.VersionService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/versions")
@RequiredArgsConstructor
public class VersionController {

    private final VersionService versionService;

    @GetMapping("/{id}")
    public VersionResponse obtenir(@PathVariable UUID id) {
        return versionService.obtenir(id);
    }

    @GetMapping("/comparer")
    public VersionService.DiffResult comparer(@RequestParam UUID versionBaseId, @RequestParam UUID versionProposeeId) {
        return versionService.comparer(versionBaseId, versionProposeeId);
    }

    @GetMapping("/{id}/fichier")
    public ResponseEntity<InputStreamResource> telecharger(@PathVariable UUID id) {
        VersionService.Telechargement t = versionService.telecharger(id);
        ContentDisposition disposition = ContentDisposition.inline().filename(t.nomFichier()).build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(t.typeContenu()))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(new InputStreamResource(t.flux()));
    }
}
