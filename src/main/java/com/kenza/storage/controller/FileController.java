package com.kenza.storage.controller;

import com.kenza.storage.model.FileMetadata;
import com.kenza.storage.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

@RestController @RequestMapping("/api/files") @RequiredArgsConstructor
public class FileController {
    private final FileStorageService fileStorageService;

    @PostMapping("/upload") @Operation(summary = "Upload a file to MinIO")
    public ResponseEntity<FileMetadata> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "anonymous") String uploadedBy) throws Exception {
        return ResponseEntity.status(201).body(fileStorageService.upload(file, uploadedBy));
    }

    @GetMapping("/{id}/url") @Operation(summary = "Get a pre-signed download URL (1 hour)")
    public ResponseEntity<Map<String, String>> getUrl(@PathVariable String id) throws Exception {
        return ResponseEntity.ok(Map.of("url", fileStorageService.getPresignedUrl(id)));
    }

    @GetMapping @Operation(summary = "List all files")
    public ResponseEntity<List<FileMetadata>> getAll() {
        return ResponseEntity.ok(fileStorageService.getAll());
    }

    @GetMapping("/user/{user}") @Operation(summary = "Files by uploader")
    public ResponseEntity<List<FileMetadata>> getByUser(@PathVariable String user) {
        return ResponseEntity.ok(fileStorageService.getByUser(user));
    }

    @DeleteMapping("/{id}") @Operation(summary = "Delete a file")
    public ResponseEntity<Void> delete(@PathVariable String id) throws Exception {
        fileStorageService.delete(id); return ResponseEntity.noContent().build();
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() { return ResponseEntity.ok("File Storage Service is running"); }
}
