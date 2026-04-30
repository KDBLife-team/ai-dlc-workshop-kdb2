package com.tableorder.auth.jwt;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JwtTokenProvider - 테이블 토큰 단위 테스트")
class JwtTokenProviderTableTest {

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider(
                "mySecretKeyForJwtTokenGenerationMustBeAtLeast256BitsLong!!",
                3600000L, 57600000L);
    }

    @Test
    @DisplayName("테이블 전용 토큰 생성 및 검증")
    void generateAndValidateTableToken() {
        String token = jwtTokenProvider.generateTableToken(1L, 5L, 3);

        assertThat(jwtTokenProvider.validateToken(token)).isTrue();
    }

    @Test
    @DisplayName("테이블 토큰에서 클레임 추출")
    void extractTableClaims() {
        String token = jwtTokenProvider.generateTableToken(1L, 5L, 3);

        Claims claims = jwtTokenProvider.getClaims(token);
        assertThat(claims.getSubject()).isEqualTo("table:5");
        assertThat(jwtTokenProvider.getStoreId(token)).isEqualTo(1L);
        assertThat(jwtTokenProvider.getTableId(token)).isEqualTo(5L);
        assertThat(jwtTokenProvider.getTableNumber(token)).isEqualTo(3);
        assertThat(jwtTokenProvider.getRole(token)).isEqualTo("TABLE");
    }

    @Test
    @DisplayName("테이블 토큰 여부 판별")
    void isTableToken() {
        String tableToken = jwtTokenProvider.generateTableToken(1L, 5L, 3);
        String adminToken = jwtTokenProvider.generateAccessToken(1L, 1L, "OWNER", "owner");

        assertThat(jwtTokenProvider.isTableToken(tableToken)).isTrue();
        assertThat(jwtTokenProvider.isTableToken(adminToken)).isFalse();
    }
}
