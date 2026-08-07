package com.trunova.idms.controller;

import com.trunova.idms.dto.ApiResponse;
import com.trunova.idms.model.OcrData;
import com.trunova.idms.repository.OcrDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class OcrController {

    private final OcrDataRepository ocrDataRepository;

    @GetMapping("/{id}/ocr")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getOcrData(@PathVariable Long id) {
        return ocrDataRepository.findByDocument_DocumentId(id)
            .map(ocr -> ResponseEntity.ok(ApiResponse.success("OCR data retrieved",
                Map.<String, Object>of(
                    "documentId",      id,
                    "extractedText",   ocr.getExtractedText() != null ? ocr.getExtractedText() : "",
                    "wordCount",       ocr.getWordCount()       != null ? ocr.getWordCount()       : 0,
                    "charCount",       ocr.getCharCount()       != null ? ocr.getCharCount()       : 0,
                    "confidenceScore", ocr.getConfidenceScore() != null ? ocr.getConfidenceScore() : 0,
                    "language",        ocr.getLanguage(),
                    "processedAt",     ocr.getProcessedAt().toString()
                ))))
            .orElse(ResponseEntity.ok(ApiResponse.success("OCR not yet processed",
                Map.<String, Object>of("documentId", id, "extractedText", "", "wordCount", 0))));
    }
}
