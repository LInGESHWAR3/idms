package com.trunova.idms;

import com.trunova.idms.dto.DocumentResponse;
import com.trunova.idms.model.Document;
import com.trunova.idms.model.User;
import com.trunova.idms.repository.DocumentRepository;
import com.trunova.idms.repository.OcrDataRepository;
import com.trunova.idms.service.AuditService;
import com.trunova.idms.service.SearchService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    @Mock DocumentRepository documentRepository;
    @Mock OcrDataRepository  ocrDataRepository;
    @Mock AuditService       auditService;

    @InjectMocks SearchService searchService;

    private User testUser() {
        return User.builder().userId(1L).email("test@example.com")
                   .role(User.Role.EMPLOYEE).isActive(true).fullName("Test User").build();
    }

    @Test
    void search_returnsMatchingDocuments() {
        User user = testUser();

        Document doc = Document.builder()
            .documentId(1L).user(user).fileName("invoice_q1.pdf")
            .filePath("/uploads/1/inv.pdf").fileType("application/pdf")
            .fileSizeKb(100L).status(Document.Status.PROCESSED).isDeleted(false).build();

        when(documentRepository.fullTextSearch(eq("invoice"), eq(1L)))
            .thenReturn(List.of(doc));
        when(ocrDataRepository.findByDocument_DocumentId(1L))
            .thenReturn(java.util.Optional.empty());
        doNothing().when(auditService).log(any(), anyString(), any(), any(), anyString(), any());

        List<DocumentResponse> results = searchService.search("invoice", user, false);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getFileName()).isEqualTo("invoice_q1.pdf");
    }

    @Test
    void search_adminSees_allDocuments() {
        User admin = User.builder().userId(99L).email("admin@trunova.com")
                         .role(User.Role.ADMIN).isActive(true).fullName("Admin").build();

        when(documentRepository.fullTextSearch(eq("report"), isNull()))
            .thenReturn(List.of());
        doNothing().when(auditService).log(any(), anyString(), any(), any(), anyString(), any());

        List<DocumentResponse> results = searchService.search("report", admin, true);

        assertThat(results).isEmpty();
        // Verify null was passed for userId (admin scope = all docs)
        verify(documentRepository).fullTextSearch("report", null);
    }
}
