package com.trunova.idms;

import com.trunova.idms.dto.DocumentResponse;
import com.trunova.idms.model.Document;
import com.trunova.idms.model.User;
import com.trunova.idms.repository.DocumentRepository;
import com.trunova.idms.service.AuditService;
import com.trunova.idms.service.DocumentService;
import com.trunova.idms.service.OcrService;
import com.trunova.idms.service.StorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    @Mock DocumentRepository documentRepository;
    @Mock StorageService     storageService;
    @Mock OcrService         ocrService;
    @Mock AuditService       auditService;
    @Mock MultipartFile      mockFile;

    @InjectMocks DocumentService documentService;

    private User testUser() {
        return User.builder().userId(1L).fullName("Test User")
                   .email("test@example.com").role(User.Role.EMPLOYEE).isActive(true).build();
    }

    @Test
    void upload_success() throws Exception {
        User user = testUser();

        when(mockFile.getOriginalFilename()).thenReturn("invoice.pdf");
        when(mockFile.getContentType()).thenReturn("application/pdf");
        when(mockFile.getSize()).thenReturn(512_000L);

        when(storageService.store(any(), anyLong())).thenReturn("/uploads/1/abc-invoice.pdf");

        Document saved = Document.builder()
            .documentId(10L).user(user).fileName("invoice.pdf")
            .filePath("/uploads/1/abc-invoice.pdf").fileType("application/pdf")
            .fileSizeKb(500L).status(Document.Status.PENDING).build();
        when(documentRepository.save(any(Document.class))).thenReturn(saved);
        doNothing().when(auditService).log(any(), anyString(), anyString(), any(), anyString(), any());
        doNothing().when(ocrService).processAsync(anyLong());

        DocumentResponse resp = documentService.upload(mockFile, "Test invoice", user);

        assertThat(resp).isNotNull();
        assertThat(resp.getDocumentId()).isEqualTo(10L);
        assertThat(resp.getFileName()).isEqualTo("invoice.pdf");
        assertThat(resp.getStatus()).isEqualTo("PENDING");
        verify(ocrService).processAsync(10L);
    }

    @Test
    void softDelete_success() {
        User user = testUser();
        Document doc = Document.builder()
            .documentId(5L).user(user).fileName("doc.pdf")
            .filePath("/uploads/1/doc.pdf").fileType("application/pdf")
            .fileSizeKb(100L).status(Document.Status.PROCESSED).isDeleted(false).build();

        when(documentRepository.findByDocumentIdAndIsDeletedFalse(5L)).thenReturn(Optional.of(doc));
        when(documentRepository.save(any())).thenReturn(doc);
        doNothing().when(auditService).log(any(), anyString(), anyString(), any(), anyString(), any());

        documentService.softDelete(5L, user);

        assertThat(doc.getIsDeleted()).isTrue();
        assertThat(doc.getDeletedAt()).isNotNull();
        verify(documentRepository).save(doc);
    }

    @Test
    void getById_notFound_throwsException() {
        when(documentRepository.findByDocumentIdAndIsDeletedFalse(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> documentService.getById(99L))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Document not found");
    }
}
