package com.trunova.idms.service;

import com.trunova.idms.model.AiClassification;
import com.trunova.idms.model.Category;
import com.trunova.idms.model.Document;
import com.trunova.idms.model.User;
import com.trunova.idms.repository.AiClassificationRepository;
import com.trunova.idms.repository.CategoryRepository;
import com.trunova.idms.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClassificationService {

    private final AiClassificationRepository aiClassificationRepository;
    private final CategoryRepository categoryRepository;
    private final DocumentRepository documentRepository;
    private final AuditService auditService;

    @Value("${app.ai.service.url}")
    private String aiServiceUrl;

    @Async("ocrTaskExecutor")
    public void classifyAsync(Long documentId, String text) {
        try {
            classify(documentId, text);
        } catch (Exception e) {
            log.error("AI classification failed for document {}: {}", documentId, e.getMessage());
        }
    }

    @Transactional
    public void classify(Long documentId, String text) {
        Document doc = documentRepository.findById(documentId)
            .orElseThrow(() -> new IllegalArgumentException("Document not found"));

        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = new HashMap<>();
        body.put("text", text);
        body.put("documentId", documentId);

        ResponseEntity<Map> response = restTemplate.postForEntity(
            aiServiceUrl, new HttpEntity<>(body, headers), Map.class
        );

        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            Map<?, ?> resp = response.getBody();
            String categoryName = (String) resp.get("category");
            double confidence   = ((Number) resp.get("confidence")).doubleValue() * 100;

            Category category = categoryRepository.findByCategoryName(categoryName)
                .orElse(categoryRepository.findByCategoryName("Other").orElseThrow());

            AiClassification classification = AiClassification.builder()
                .document(doc)
                .predictedCategory(category)
                .confidenceScore(BigDecimal.valueOf(confidence))
                .build();
            aiClassificationRepository.save(classification);

            doc.setCategory(category);
            doc.setUpdatedAt(LocalDateTime.now());
            documentRepository.save(doc);
            log.info("AI classified doc {} as {} ({:.1f}%)", documentId, categoryName, confidence);
        }
    }

    @Transactional
    public void overrideClassification(Long documentId, Long categoryId, User user) {
        AiClassification classification = aiClassificationRepository
            .findByDocument_DocumentId(documentId)
            .orElseThrow(() -> new IllegalArgumentException("No classification found"));

        Category overrideCategory = categoryRepository.findById(categoryId)
            .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        classification.setIsOverridden(true);
        classification.setOverrideCategory(overrideCategory);
        classification.setOverriddenBy(user);
        classification.setOverriddenAt(LocalDateTime.now());
        aiClassificationRepository.save(classification);

        Document doc = classification.getDocument();
        doc.setCategory(overrideCategory);
        doc.setUpdatedAt(LocalDateTime.now());
        documentRepository.save(doc);

        auditService.log(user, "OVERRIDE", "DOCUMENT", documentId,
            "Overrode AI classification to: " + overrideCategory.getCategoryName(), null);
    }
}
