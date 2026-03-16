package com.tech_peak.sp.service;

import java.io.InputStream;

public interface FileStorageService {
    String uploadFile(String objectName, InputStream inputStream, String contentType, long contentLength);
    void deleteFile(String objectName);
    String getFileUrl(String objectName);
}
