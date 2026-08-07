package com.trunova.idms.controller;

import com.trunova.idms.dto.ApiResponse;
import com.trunova.idms.dto.DocumentResponse;
import com.trunova.idms.model.User;
import com.trunova.idms.service.ClassificationService;
import com.trunova.idms.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;
    private final ClassificationService classificationService;

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<DocumentResponse>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description,
            @AuthenticationPrincipal User currentUser) throws IOException {
        DocumentResponse resp = documentService.upload(file, description, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Document uploaded successfully", resp));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<DocumentResponse>>> list(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "uploadedAt") String sort,
            @AuthenticationPrincipal User currentUser) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(sort).descending());
        boolean isAdmin = currentUser.getRole() == User.Role.ADMIN;
        Page<DocumentResponse> docs = isAdmin
                ? documentService.listAll(pageable)
                : documentService.listForUser(currentUser, pageable);
        return ResponseEntity.ok(ApiResponse.success("Documents retrieved", docs));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DocumentResponse>> getById(
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Document found", documentService.getById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DocumentResponse>> update(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal User currentUser) {
        DocumentResponse resp = documentService.updateMetadata(id, body.get("description"), currentUser);
        return ResponseEntity.ok(ApiResponse.success("Document updated", resp));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        documentService.softDelete(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Document deleted", null));
    }

    @PutMapping("/{id}/classify")
    public ResponseEntity<ApiResponse<Void>> overrideClassification(
            @PathVariable Long id,
            @RequestBody Map<String, Long> body,
            @AuthenticationPrincipal User currentUser) {
        classificationService.overrideClassification(id, body.get("categoryId"), currentUser);
        return ResponseEntity.ok(ApiResponse.success("Classification updated", null));
    }
}
