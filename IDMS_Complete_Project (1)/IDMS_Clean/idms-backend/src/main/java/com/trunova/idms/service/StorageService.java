package com.trunova.idms.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
@Slf4j
public class StorageService {

    @Value("${app.upload.dir}")
    private String uploadDir;

    private static final java.util.Set<String> ALLOWED_TYPES = java.util.Set.of(
        "application/pdf", "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.ms-excel",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "image/png", "image/jpeg", "image/tiff"
    );

    public String store(MultipartFile file, Long userId) throws IOException {
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("File type not supported: " + contentType);
        }
        if (file.getSize() > 50L * 1024 * 1024) {
            throw new IllegalArgumentException("File exceeds 50 MB limit");
        }
        String uuid = UUID.randomUUID().toString();
        String originalName = Paths.get(file.getOriginalFilename()).getFileName().toString();
        String safeName = uuid + "-" + originalName.replaceAll("[^a-zA-Z0-9._-]", "_");

        Path userDir = Paths.get(uploadDir, String.valueOf(userId));
        Files.createDirectories(userDir);
        Path target = userDir.resolve(safeName);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        log.info("Stored file: {}", target);
        return target.toString();
    }

    public void delete(String filePath) {
        try { Files.deleteIfExists(Paths.get(filePath)); }
        catch (IOException e) { log.warn("Could not delete file: {}", filePath, e); }
    }

    public boolean isSupported(String contentType) {
        return ALLOWED_TYPES.contains(contentType);
    }
}
