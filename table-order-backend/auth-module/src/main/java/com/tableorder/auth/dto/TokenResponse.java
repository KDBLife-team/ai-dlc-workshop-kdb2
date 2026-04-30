package com.tableorder.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * 인증 성공 시 반환되는 토큰 응답 DTO.
 *
 * <p>Access Token, Refresh Token과 함께 사용자/매장 기본 정보를 포함한다.</p>
 */
@Getter
@Builder
@AllArgsConstructor
public class TokenResponse {

    /** JWT Access Token (API 요청 시 Authorization 헤더에 사용) */
    private String accessToken;

    /** JWT Refresh Token (Access Token 만료 시 갱신에 사용) */
    private String refreshToken;

    /** 사용자 역할 (OWNER 또는 MANAGER) */
    private String role;

    /** 소속 매장 ID */
    private Long storeId;

    /** 소속 매장명 */
    private String storeName;

    /** 로그인한 사용자명 */
    private String username;
}
