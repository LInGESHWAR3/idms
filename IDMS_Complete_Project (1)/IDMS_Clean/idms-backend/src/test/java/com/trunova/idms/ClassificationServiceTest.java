package com.trunova.idms;

import com.trunova.idms.model.*;
import com.trunova.idms.repository.*;
import com.trunova.idms.service.AuditService;
import com.trunova.idms.service.ClassificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClassificationServiceTest {

    @Mock AiClassificationRepository aiClassificationRepository;
    @Mock CategoryRepository          categoryRepository;
    @Mock DocumentRepository          documentRepository;
    @Mock AuditService                auditService;

    @InjectMocks ClassificationService classificationService;

    @Test
    void overrideClassification_success() {
        User user = User.builder().userId(1L).fullName("Test").email("t@t.com")
                        .role(User.Role.MANAGER).isActive(true).build();

        Category invoiceCat = Category.builder().categoryId(1L).categoryName("Invoice").build();
        Category contractCat = Category.builder().categoryId(2L).categoryName("Contract").build();

        Document doc = Document.builder().documentId(10L).user(user)
            .fileName("doc.pdf").filePath("/uploads/doc.pdf").fileType("application/pdf")
            .fileSizeKb(100L).status(Document.Status.PROCESSED).isDeleted(false)
            .category(invoiceCat).build();

        AiClassification clf = AiClassification.builder()
            .classificationId(1L).document(doc)
            .predictedCategory(invoiceCat)
            .confidenceScore(BigDecimal.valueOf(90.0))
            .isOverridden(false).build();

        when(aiClassificationRepository.findByDocument_DocumentId(10L)).thenReturn(Optional.of(clf));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(contractCat));
        when(aiClassificationRepository.save(any())).thenReturn(clf);
        when(documentRepository.save(any())).thenReturn(doc);
        doNothing().when(auditService).log(any(), anyString(), anyString(), any(), anyString(), any());

        classificationService.overrideClassification(10L, 2L, user);

        assertThat(clf.getIsOverridden()).isTrue();
        assertThat(clf.getOverrideCategory().getCategoryName()).isEqualTo("Contract");
        assertThat(clf.getOverriddenBy()).isEqualTo(user);
        verify(auditService).log(any(), eq("OVERRIDE"), eq("DOCUMENT"), eq(10L), anyString(), any());
    }
}
