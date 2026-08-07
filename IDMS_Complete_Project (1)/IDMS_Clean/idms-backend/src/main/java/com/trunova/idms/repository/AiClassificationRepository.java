package com.trunova.idms.repository;

import com.trunova.idms.model.AiClassification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AiClassificationRepository extends JpaRepository<AiClassification, Long> {
    Optional<AiClassification> findByDocument_DocumentId(Long documentId);
}
