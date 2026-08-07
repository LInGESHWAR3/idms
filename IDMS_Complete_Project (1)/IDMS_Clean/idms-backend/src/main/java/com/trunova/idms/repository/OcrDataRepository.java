package com.trunova.idms.repository;

import com.trunova.idms.model.OcrData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface OcrDataRepository extends JpaRepository<OcrData, Long> {
    Optional<OcrData> findByDocument_DocumentId(Long documentId);
}
