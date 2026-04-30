package com.tableorder.auth.controller;

import com.tableorder.auth.dto.LoginRequest;
import com.tableorder.auth.dto.RefreshRequest;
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

/**
 * 인증 관련 REST API 컨트롤러.
 *
 * <p>관리자 로그인, 로그아웃, 토큰 갱신 엔드포인트를 제공한다.</p>
 *
 * <p>기본 경로: {@code /api/v1/auth}</p>
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 관리자(OWNER/MANAGER) 로그인을 처리한다.
     *
     * <p>매장 코드, 사용자명, 비밀번호를 검증하고 JWT 토큰 쌍을 발급한다.</p>
     *
     * @param request 로그인 요청 (storeCode, username, password)
     * @return Access Token과 Refresh Token을 포함한 응답
     */
    @PostMapping("/admin/login")
    public ResponseEntity<ApiResponse<TokenResponse>> adminLogin(
            @Valid @RequestBody LoginRequest request) {
        TokenResponse response = authService.adminLogin(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 관리자 로그아웃을 처리한다.
     *
     * <p>해당 사용자의 모든 Refresh Token을 삭제한다.</p>
     *
     * @param userDetails JWT에서 추출한 인증된 사용자 정보
     * @return 로그아웃 완료 메시지
     */
    @PostMapping("/admin/logout")
    public ResponseEntity<ApiResponse<Void>> adminLogout(
            @AuthenticationPrincipal JwtUserDetails userDetails) {
        authService.logout(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null, "로그아웃되었습니다."));
    }

    /**
     * Refresh Token을 사용하여 새로운 토큰 쌍을 발급한다.
     *
     * <p>기존 Refresh Token은 삭제되고 새로운 토큰 쌍이 생성된다 (Token Rotation).</p>
     *
     * @param request Refresh Token을 포함한 요청
     * @return 새로운 Access Token과 Refresh Token
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<TokenResponse>> refreshToken(
            @Valid @RequestBody RefreshRequest request) {
        TokenResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
