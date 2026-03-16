package com.tech_peak.sp.service.impl;

import com.tech_peak.sp.config.MinioConfig;
import com.tech_peak.sp.service.FileStorageService;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;

@Service
public class MinioStorageServiceImpl implements FileStorageService {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    @Autowired
    public MinioStorageServiceImpl(MinioClient minioClient, MinioConfig minioConfig) {
        this.minioClient = minioClient;
        this.minioConfig = minioConfig;
    }

    @Override
    public String uploadFile(String objectName, InputStream inputStream, String contentType, long contentLength) {
        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(objectName)
                            .stream(inputStream, contentLength, -1)
                            .contentType(contentType)
                            .build()
            );
            return getFileUrl(objectName);
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload file: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteFile(String objectName) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(objectName)
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete file: " + e.getMessage(), e);
        }
    }

    @Override
    public String getFileUrl(String objectName) {
        try {
            return String.format("%s/%s/%s", 
                    minioConfig.getBucketName(),
                    minioConfig.getBucketName(),
                    objectName);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get file URL: " + e.getMessage(), e);
        }
    }

    public String uploadTenantFile(UUID tenantId, MultipartFile file, String type) {
        String extension = getFileExtension(file.getOriginalFilename());
        String objectName = String.format("tenants/%s/%s/%s%s", tenantId, type, UUID.randomUUID(), extension);
        try {
            return uploadFile(objectName, file.getInputStream(), file.getContentType(), file.getSize());
        } catch (java.io.IOException e) {
            throw new RuntimeException("Failed to upload file: " + e.getMessage(), e);
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null) return "";
        int lastDot = filename.lastIndexOf('.');
        return lastDot > 0 ? filename.substring(lastDot) : "";
    }
}
