package com.kenza.storage.service;

import com.kenza.storage.model.FileMetadata;
import com.kenza.storage.repository.FileRepository;
import io.minio.*;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service @RequiredArgsConstructor
public class FileStorageService {

    private final MinioClient minioClient;
    private final FileRepository fileRepository;

    @Value("${minio.bucket}") private String bucket;

    public FileMetadata upload(MultipartFile file, String uploadedBy) throws Exception {
        ensureBucket();
        String storedName = UUID.randomUUID() + "-" + file.getOriginalFilename();

        minioClient.putObject(PutObjectArgs.builder()
                .bucket(bucket).object(storedName)
                .stream(file.getInputStream(), file.getSize(), -1)
                .contentType(file.getContentType()).build());

        FileMetadata meta = FileMetadata.builder()
                .originalName(file.getOriginalFilename()).storedName(storedName)
                .contentType(file.getContentType()).size(file.getSize())
                .bucket(bucket).uploadedBy(uploadedBy).build();
        return fileRepository.save(meta);
    }

    public String getPresignedUrl(String id) throws Exception {
        FileMetadata meta = fileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found: " + id));
        return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                .method(Method.GET).bucket(bucket).object(meta.getStoredName())
                .expiry(1, TimeUnit.HOURS).build());
    }

    public List<FileMetadata> getAll() { return fileRepository.findAll(); }
    public List<FileMetadata> getByUser(String user) { return fileRepository.findByUploadedBy(user); }

    public void delete(String id) throws Exception {
        FileMetadata meta = fileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found: " + id));
        minioClient.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(meta.getStoredName()).build());
        fileRepository.delete(meta);
    }

    private void ensureBucket() throws Exception {
        boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
        if (!exists) minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
    }
}
