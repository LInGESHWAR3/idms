package com.trunova.idms.repository;

import com.trunova.idms.model.Document;
import com.trunova.idms.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    Page<Document> findByUserAndIsDeletedFalse(User user, Pageable pageable);

    Page<Document> findByIsDeletedFalse(Pageable pageable);

    Optional<Document> findByDocumentIdAndIsDeletedFalse(Long id);

    @Query("SELECT d FROM Document d WHERE d.isDeleted = false " +
           "AND (:userId IS NULL OR d.user.userId = :userId) " +
           "AND (:categoryId IS NULL OR d.category.categoryId = :categoryId) " +
           "AND (:status IS NULL OR d.status = :status)")
    Page<Document> findFiltered(
        @Param("userId") Long userId,
        @Param("categoryId") Long categoryId,
        @Param("status") Document.Status status,
        Pageable pageable
    );

    @Query(value = """
        SELECT d.* FROM documents d
        LEFT JOIN ocr_data o ON d.document_id = o.document_id
        WHERE d.is_deleted = false
        AND (:userId IS NULL OR d.user_id = :userId)
        AND MATCH(d.file_name, d.description) AGAINST (:query IN NATURAL LANGUAGE MODE)
           OR MATCH(o.extracted_text) AGAINST (:query IN NATURAL LANGUAGE MODE)
        ORDER BY (
            MATCH(d.file_name, d.description) AGAINST (:query IN NATURAL LANGUAGE MODE) +
            COALESCE(MATCH(o.extracted_text) AGAINST (:query IN NATURAL LANGUAGE MODE), 0)
        ) DESC
        """, nativeQuery = true)
    List<Document> fullTextSearch(
        @Param("query") String query,
        @Param("userId") Long userId
    );

    @Query("SELECT COUNT(d) FROM Document d WHERE d.isDeleted = false")
    Long countActive();

    @Query("SELECT COALESCE(SUM(d.fileSizeKb), 0) FROM Document d WHERE d.isDeleted = false")
    Long totalStorageKb();
}
