package com.trunova.idms.controller;

import com.trunova.idms.dto.AnalyticsResponse;
import com.trunova.idms.dto.ApiResponse;
import com.trunova.idms.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<AnalyticsResponse>> summary() {
        return ResponseEntity.ok(ApiResponse.success("Analytics retrieved", analyticsService.getSummary()));
    }
}
