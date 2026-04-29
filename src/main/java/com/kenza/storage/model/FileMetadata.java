package com.kenza.storage.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name = "files")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class FileMetadata {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    @Column(nullable = false) private String originalName;
    @Column(nullable = false) private String storedName;
    @Column(nullable = false) private String contentType;
    private long size;
    private String bucket;
    private String uploadedBy;
    private LocalDateTime uploadedAt;
    @PrePersist protected void onCreate() { uploadedAt = LocalDateTime.now(); }
}
