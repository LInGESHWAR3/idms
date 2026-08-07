package com.trunova.idms.service;

import com.trunova.idms.dto.AnalyticsResponse;
import com.trunova.idms.repository.AuditLogRepository;
import com.trunova.idms.repository.DocumentRepository;
import com.trunova.idms.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public AnalyticsResponse getSummary() {
        Long totalDocs  = documentRepository.countActive();
        Long totalUsers = userRepository.count();
        Long storageKb  = documentRepository.totalStorageKb();

        // Category distribution
        @SuppressWarnings("unchecked")
        List<Object[]> catDist = entityManager.createQuery(
            "SELECT c.categoryName, c.colorCode, COUNT(d) FROM Document d " +
            "JOIN d.category c WHERE d.isDeleted = false GROUP BY c.categoryName, c.colorCode"
        ).getResultList();

        List<Map<String, Object>> categoryData = new ArrayList<>();
        catDist.forEach(row -> {
            Map<String, Object> m = new HashMap<>();
            m.put("name",  row[0]);
            m.put("color", row[1]);
            m.put("count", row[2]);
            categoryData.add(m);
        });

        // Upload trend (last 30 days)
        @SuppressWarnings("unchecked")
        List<Object[]> trend = entityManager.createNativeQuery(
            "SELECT DATE(uploaded_at) as day, COUNT(*) as cnt " +
            "FROM documents WHERE is_deleted = false " +
            "AND uploaded_at >= DATE_SUB(NOW(), INTERVAL 30 DAY) " +
            "GROUP BY DATE(uploaded_at) ORDER BY day"
        ).getResultList();

        List<Map<String, Object>> trendData = new ArrayList<>();
        trend.forEach(row -> {
            Map<String, Object> m = new HashMap<>();
            m.put("date",  row[0].toString());
            m.put("count", row[1]);
            trendData.add(m);
        });

        // Top uploaders
        @SuppressWarnings("unchecked")
        List<Object[]> uploaders = entityManager.createQuery(
            "SELECT u.fullName, COUNT(d) FROM Document d JOIN d.user u " +
            "WHERE d.isDeleted = false GROUP BY u.fullName ORDER BY COUNT(d) DESC"
        ).setMaxResults(5).getResultList();

        List<Map<String, Object>> uploaderData = new ArrayList<>();
        uploaders.forEach(row -> {
            Map<String, Object> m = new HashMap<>();
            m.put("name",  row[0]);
            m.put("count", row[1]);
            uploaderData.add(m);
        });

        // OCR stats
        @SuppressWarnings("unchecked")
        List<Object[]> ocrStats = entityManager.createQuery(
            "SELECT d.status, COUNT(d) FROM Document d WHERE d.isDeleted = false " +
            "AND d.status IN ('PROCESSED','FAILED') GROUP BY d.status"
        ).getResultList();

        long processed = 0, failed = 0;
        for (Object[] row : ocrStats) {
            if ("PROCESSED".equals(row[0].toString())) processed = (long) row[1];
            else if ("FAILED".equals(row[0].toString()))    failed    = (long) row[1];
        }

        return AnalyticsResponse.builder()
            .totalDocuments(totalDocs)
            .totalUsers(totalUsers)
            .storageUsedKb(storageKb)
            .ocrProcessedCount(processed)
            .ocrFailedCount(failed)
            .uploadTrend(trendData)
            .categoryDistribution(categoryData)
            .topUploaders(uploaderData)
            .build();
    }
}
