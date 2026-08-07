package com.trunova.idms.service;

import com.trunova.idms.model.Document;
import com.trunova.idms.model.OcrData;
import com.trunova.idms.repository.DocumentRepository;
import com.trunova.idms.repository.OcrDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.apache.tika.Tika;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileInputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class OcrService {

    private final DocumentRepository documentRepository;
    private final OcrDataRepository ocrDataRepository;
    private final ClassificationService classificationService;

    @Value("${app.tesseract.data-path}")
    private String tessDataPath;

    @Async("ocrTaskExecutor")
    public void processAsync(Long documentId) {
        int attempt = 0;
        while (attempt < 3) {
            attempt++;
            try {
                process(documentId);
                return;
            } catch (Exception e) {
                log.error("OCR attempt {}/3 failed for doc {}: {}", attempt, documentId, e.getMessage());
                if (attempt < 3) {
                    try { Thread.sleep(attempt * 30_000L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                } else {
                    markFailed(documentId);
                }
            }
        }
    }

    @Transactional
    private void process(Long documentId) throws Exception {
        Document doc = documentRepository.findById(documentId)
            .orElseThrow(() -> new IllegalArgumentException("Document not found: " + documentId));

        doc.setStatus(Document.Status.PROCESSING);
        documentRepository.save(doc);

        String extractedText;
        BigDecimal confidence = BigDecimal.valueOf(95.0);

        String mimeType = doc.getFileType();
        if (mimeType != null && mimeType.startsWith("image/")) {
            extractedText = extractWithTesseract(doc.getFilePath());
            confidence = BigDecimal.valueOf(88.0);
        } else {
            extractedText = extractWithTika(doc.getFilePath());
        }

        int wordCount = extractedText != null ? extractedText.split("\\s+").length : 0;
        int charCount = extractedText != null ? extractedText.length() : 0;

        OcrData ocrData = OcrData.builder()
            .document(doc)
            .extractedText(extractedText)
            .confidenceScore(confidence)
            .wordCount(wordCount)
            .charCount(charCount)
            .build();

        ocrDataRepository.save(ocrData);

        doc.setStatus(Document.Status.PROCESSED);
        doc.setUpdatedAt(LocalDateTime.now());
        documentRepository.save(doc);
        log.info("OCR completed for document {}, words: {}", documentId, wordCount);

        // Trigger AI classification
        if (extractedText != null && !extractedText.isBlank()) {
            classificationService.classifyAsync(documentId, extractedText);
        }
    }

    private String extractWithTika(String filePath) throws Exception {
        BodyContentHandler handler = new BodyContentHandler(-1);
        AutoDetectParser parser = new AutoDetectParser();
        Metadata metadata = new Metadata();
        try (FileInputStream fis = new FileInputStream(filePath)) {
            parser.parse(fis, handler, metadata, new org.apache.tika.parser.ParseContext());
            return handler.toString().trim();
        }
    }

    private String extractWithTesseract(String filePath) throws TesseractException {
        Tesseract tesseract = new Tesseract();
        tesseract.setDatapath(tessDataPath);
        tesseract.setLanguage("eng");
        tesseract.setPageSegMode(1);
        tesseract.setOcrEngineMode(1);
        return tesseract.doOCR(new File(filePath));
    }

    @Transactional
    private void markFailed(Long documentId) {
        documentRepository.findById(documentId).ifPresent(doc -> {
            doc.setStatus(Document.Status.FAILED);
            doc.setUpdatedAt(LocalDateTime.now());
            documentRepository.save(doc);
            log.error("OCR permanently failed for document {}", documentId);
        });
    }
}
