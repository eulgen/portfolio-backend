package com.portfolio.portfolio.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.portfolio.portfolio.entity.StoredFile;
import com.portfolio.portfolio.service.FileService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "Fichiers")
@RestController
@RequiredArgsConstructor
public class FileController {

    private final FileService service;

    @ApiResponse(responseCode = "201", description = "Fichier enregistré")
    @Operation(summary = "Envoyer un fichier", description = "JPEG, PNG, WebP, GIF ou PDF, 5 Mo maximum.")
    @PostMapping(path = "/api/admin/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "bearer")
    public ResponseEntity<Map<String, String>> upload(@RequestParam("file") MultipartFile file) throws IOException {
        UUID id = service.save(file);
        String url = "/api/files/" + id;
        return ResponseEntity.created(URI.create(url)).body(Map.of("id", id.toString(), "url", url));
    }

    @Operation(summary = "Lire un fichier", description = "Route publique.")
    @GetMapping("/api/files/{id}")
    public ResponseEntity<byte[]> download(@PathVariable UUID id) {
        StoredFile file = service.get(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.getContentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic())
                .body(file.getData());
    }
}
