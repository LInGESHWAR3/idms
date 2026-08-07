package com.trunova.idms.controller;

import com.trunova.idms.dto.ApiResponse;
import com.trunova.idms.model.User;
import com.trunova.idms.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<User>> getProfile(@AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved", currentUser));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<User>> updateProfile(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal User currentUser) {
        User updated = userService.updateProfile(
            currentUser.getUserId(),
            body.get("fullName"),
            body.get("profilePic")
        );
        return ResponseEntity.ok(ApiResponse.success("Profile updated", updated));
    }

    @PutMapping("/me/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal User currentUser) {
        userService.changePassword(
            currentUser.getUserId(),
            body.get("currentPassword"),
            body.get("newPassword")
        );
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully", null));
    }
}
