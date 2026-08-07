package com.trunova.idms.service;

import com.trunova.idms.dto.DocumentResponse;
import com.trunova.idms.model.Document;
import com.trunova.idms.model.User;
import com.trunova.idms.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final StorageService storageService;
    private final OcrService ocrService;
    private final AuditService auditService;

    @Transactional
    public DocumentResponse upload(MultipartFile file, String description,
                                   User uploader) throws IOException {
        String filePath = storageService.store(file, uploader.getUserId());

        Document doc = Document.builder()
            .user(uploader)
            .fileName(file.getOriginalFilename())
            .filePath(filePath)
            .fileType(file.getContentType())
            .fileSizeKb(file.getSize() / 1024)
            .description(description)
            .status(Document.Status.PENDING)
            .build();

        doc = documentRepository.save(doc);
        final Long docId = doc.getDocumentId();
        auditService.log(uploader, "UPLOAD", "DOCUMENT", docId, "Uploaded: " + file.getOriginalFilename(), null);

        // Trigger async OCR → AI pipeline
        ocrService.processAsync(docId);
        return DocumentResponse.fromEntity(doc);
    }

    public Page<DocumentResponse> listForUser(User user, Pageable pageable) {
        return documentRepository.findByUserAndIsDeletedFalse(user, pageable)
            .map(DocumentResponse::fromEntity);
    }

    public Page<DocumentResponse> listAll(Pageable pageable) {
        return documentRepository.findByIsDeletedFalse(pageable)
            .map(DocumentResponse::fromEntity);
    }

    public DocumentResponse getById(Long id) {
        Document doc = documentRepository.findByDocumentIdAndIsDeletedFalse(id)
            .orElseThrow(() -> new IllegalArgumentException("Document not found"));
        return DocumentResponse.fromEntity(doc);
    }

    @Transactional
    public DocumentResponse updateMetadata(Long id, String description, User user) {
        Document doc = documentRepository.findByDocumentIdAndIsDeletedFalse(id)
            .orElseThrow(() -> new IllegalArgumentException("Document not found"));
        doc.setDescription(description);
        doc.setUpdatedAt(LocalDateTime.now());
        doc = documentRepository.save(doc);
        auditService.log(user, "UPDATE", "DOCUMENT", id, "Updated metadata", null);
        return DocumentResponse.fromEntity(doc);
    }

    @Transactional
    public void softDelete(Long id, User user) {
        Document doc = documentRepository.findByDocumentIdAndIsDeletedFalse(id)
            .orElseThrow(() -> new IllegalArgumentException("Document not found"));
        doc.setIsDeleted(true);
        doc.setDeletedAt(LocalDateTime.now());
        documentRepository.save(doc);
        auditService.log(user, "DELETE", "DOCUMENT", id, "Soft deleted: " + doc.getFileName(), null);
    }
}
