package com.trunova.idms.dto;

import com.trunova.idms.model.Document;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class DocumentResponse {
    private Long documentId;
    private String fileName;
    private String fileType;
    private Long fileSizeKb;
    private String status;
    private String description;
    private Integer version;
    private LocalDateTime uploadedAt;
    private LocalDateTime updatedAt;

    // Category info
    private Long categoryId;
    private String categoryName;
    private String categoryColor;

    // Uploader info
    private Long uploadedBy;
    private String uploaderName;

    // OCR / AI summary
    private Integer wordCount;
    private Double ocrConfidence;
    private Double aiConfidence;
    private Boolean aiOverridden;
    private String matchSnippet;     // for search results

    public static DocumentResponse fromEntity(Document d) {
        DocumentResponse.DocumentResponseBuilder b = DocumentResponse.builder()
            .documentId(d.getDocumentId())
            .fileName(d.getFileName())
            .fileType(d.getFileType())
            .fileSizeKb(d.getFileSizeKb())
            .status(d.getStatus().name())
            .description(d.getDescription())
            .version(d.getVersion())
            .uploadedAt(d.getUploadedAt())
            .updatedAt(d.getUpdatedAt())
            .uploadedBy(d.getUser().getUserId())
            .uploaderName(d.getUser().getFullName());

        if (d.getCategory() != null) {
            b.categoryId(d.getCategory().getCategoryId())
             .categoryName(d.getCategory().getCategoryName())
             .categoryColor(d.getCategory().getColorCode());
        }
        return b.build();
    }
}
