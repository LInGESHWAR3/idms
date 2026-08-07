package com.trunova.idms.service;

import com.trunova.idms.dto.DocumentResponse;
import com.trunova.idms.model.Document;
import com.trunova.idms.model.User;
import com.trunova.idms.repository.DocumentRepository;
import com.trunova.idms.repository.OcrDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SearchService {

    private final DocumentRepository documentRepository;
    private final OcrDataRepository ocrDataRepository;
    private final AuditService auditService;

    public List<DocumentResponse> search(String query, User user, boolean isAdmin) {
        Long userId = isAdmin ? null : user.getUserId();

        List<Document> results = documentRepository.fullTextSearch(query, userId);

        // Async audit
        logSearchAsync(user, query);

        return results.stream()
            .map(doc -> {
                DocumentResponse resp = DocumentResponse.fromEntity(doc);
                // Build match snippet from OCR text
                ocrDataRepository.findByDocument_DocumentId(doc.getDocumentId())
                    .ifPresent(ocr -> {
                        String text = ocr.getExtractedText();
                        if (text != null) {
                            resp.setMatchSnippet(buildSnippet(text, query));
                        }
                    });
                return resp;
            })
            .collect(Collectors.toList());
    }

    private String buildSnippet(String text, String query) {
        String lowerText  = text.toLowerCase();
        String lowerQuery = query.toLowerCase();
        int idx = lowerText.indexOf(lowerQuery);
        if (idx < 0) return text.substring(0, Math.min(150, text.length())) + "...";
        int start = Math.max(0, idx - 60);
        int end   = Math.min(text.length(), idx + query.length() + 60);
        return (start > 0 ? "..." : "") + text.substring(start, end) + (end < text.length() ? "..." : "");
    }

    @Async
    private void logSearchAsync(User user, String query) {
        auditService.log(user, "SEARCH", null, null, "Searched: " + query, null);
    }
}
