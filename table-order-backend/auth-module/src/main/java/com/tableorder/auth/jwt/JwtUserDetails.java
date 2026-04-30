package com.tableorder.auth.jwt;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * JWT 토큰에서 추출한 인증된 사용자 정보를 담는 클래스.
 *
 * <p>SecurityContext의 Principal로 저장되며,
 * 컨트롤러에서 {@code @AuthenticationPrincipal}로 주입받아 사용한다.</p>
 */
@Getter
@AllArgsConstructor
public class JwtUserDetails {

    /** 사용자 고유 ID */
    private final Long userId;

    /** 소속 매장 ID */
    private final Long storeId;

    /** 사용자명 */
    private final String username;

    /** 사용자 역할 (OWNER 또는 MANAGER) */
    private final String role;
}
