package com.kenza.storage.repository;
import com.kenza.storage.model.FileMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface FileRepository extends JpaRepository<FileMetadata, String> {
    List<FileMetadata> findByUploadedBy(String uploadedBy);
    List<FileMetadata> findByContentTypeStartingWith(String type);
}
