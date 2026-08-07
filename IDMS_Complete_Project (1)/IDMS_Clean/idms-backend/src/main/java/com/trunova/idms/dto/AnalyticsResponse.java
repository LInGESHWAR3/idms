package com.trunova.idms.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data @Builder
public class AnalyticsResponse {
    private Long totalDocuments;
    private Long totalUsers;
    private Long storageUsedKb;
    private Long ocrProcessedCount;
    private Long ocrFailedCount;
    private List<Map<String, Object>> uploadTrend;
    private List<Map<String, Object>> categoryDistribution;
    private List<Map<String, Object>> topUploaders;
}
