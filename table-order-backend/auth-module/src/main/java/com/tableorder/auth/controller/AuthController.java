package com.tableorder.auth.controller;

import com.tableorder.auth.dto.LoginRequest;
import com.tableorder.auth.dto.RefreshRequest;
import com.tableorder.auth.dto.TableLoginRequest;
import com.tableorder.auth.dto.TokenResponse;
import com.tableorder.auth.jwt.JwtUserDetails;
import com.tableorder.auth.service.AuthService;
import com.tableorder.common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/admin/login")
    public ResponseEntity<ApiResponse<TokenResponse>> adminLogin(
            @Valid @RequestBody LoginRequest request) {
        TokenResponse response = authService.adminLogin(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/table/login")
    public ResponseEntity<ApiResponse<TokenResponse>> tableLogin(
            @Valid @RequestBody TableLoginRequest request) {
        TokenResponse response = authService.tableLogin(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/admin/logout")
    public ResponseEntity<ApiResponse<Void>> adminLogout(
            @AuthenticationPrincipal JwtUserDetails userDetails) {
        authService.logout(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null, "로그아웃되었습니다."));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<TokenResponse>> refreshToken(
            @Valid @RequestBody RefreshRequest request) {
        TokenResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
