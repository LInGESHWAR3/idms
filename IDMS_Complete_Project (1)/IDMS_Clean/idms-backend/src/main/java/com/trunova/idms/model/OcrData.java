package com.trunova.idms.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ocr_data")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OcrData {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long ocrId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false, unique = true)
    private Document document;

    @Column(columnDefinition = "LONGTEXT")
    private String extractedText;

    @Column(length = 10) @Builder.Default
    private String language = "en";

    @Column(precision = 5, scale = 2)
    private BigDecimal confidenceScore;

    private Integer wordCount;
    private Integer charCount;

    @Column(nullable = false, updatable = false)
    @Builder.Default private LocalDateTime processedAt = LocalDateTime.now();
}
