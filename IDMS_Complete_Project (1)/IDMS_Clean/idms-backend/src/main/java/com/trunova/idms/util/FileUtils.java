package com.trunova.idms.util;

import java.util.Set;

public class FileUtils {

    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
        "application/pdf",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.ms-excel",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "image/png", "image/jpeg", "image/tiff"
    );

    private static final long MAX_SIZE_BYTES = 50L * 1024 * 1024; // 50 MB

    public static boolean isAllowedType(String mimeType) {
        return mimeType != null && ALLOWED_MIME_TYPES.contains(mimeType.toLowerCase());
    }

    public static boolean isWithinSizeLimit(long sizeBytes) {
        return sizeBytes <= MAX_SIZE_BYTES;
    }

    public static String getExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) return "";
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
    }

    public static boolean isImageType(String mimeType) {
        return mimeType != null && mimeType.startsWith("image/");
    }

    public static String sanitizeFileName(String fileName) {
        if (fileName == null) return "untitled";
        return fileName.replaceAll("[^a-zA-Z0-9._\\-]", "_");
    }
}
