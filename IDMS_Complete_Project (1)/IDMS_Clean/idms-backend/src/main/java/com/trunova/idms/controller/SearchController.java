package com.trunova.idms.controller;

import com.trunova.idms.dto.ApiResponse;
import com.trunova.idms.dto.DocumentResponse;
import com.trunova.idms.model.User;
import com.trunova.idms.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<DocumentResponse>>> search(
            @RequestParam String q,
            @AuthenticationPrincipal User currentUser) {

        boolean isAdmin = currentUser.getRole() == User.Role.ADMIN
                       || currentUser.getRole() == User.Role.MANAGER;
        List<DocumentResponse> results = searchService.search(q, currentUser, isAdmin);
        return ResponseEntity.ok(ApiResponse.success(
                results.size() + " result(s) found", results));
    }
}
