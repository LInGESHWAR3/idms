package com.trunova.idms.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ai_classification")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AiClassification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long classificationId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false, unique = true)
    private Document document;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "predicted_category_id", nullable = false)
    private Category predictedCategory;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal confidenceScore;

    @Column(nullable = false) @Builder.Default
    private Boolean isOverridden = false;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "override_category_id")
    private Category overrideCategory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "overridden_by")
    private User overriddenBy;

    private LocalDateTime overriddenAt;

    @Column(nullable = false, updatable = false)
    @Builder.Default private LocalDateTime classifiedAt = LocalDateTime.now();
}
