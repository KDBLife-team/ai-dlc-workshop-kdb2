package com.tableorder.auth.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 토큰 생성 및 검증을 담당하는 컴포넌트.
 *
 * <p>HMAC-SHA 알고리즘을 사용하여 Access Token과 Refresh Token을 생성하고,
 * 토큰에서 사용자 정보(userId, storeId, role, username)를 추출한다.</p>
 */
@Slf4j
@Component
public class JwtTokenProvider {

    private final SecretKey secretKey;
    private final long accessTokenExpiration;
    private final long refreshTokenExpiration;

    /**
     * JWT 설정값을 주입받아 초기화한다.
     *
     * @param secret                JWT 서명에 사용할 비밀키 문자열 (최소 256비트)
     * @param accessTokenExpiration Access Token 만료 시간 (밀리초)
     * @param refreshTokenExpiration Refresh Token 만료 시간 (밀리초)
     */
    public JwtTokenProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-expiration}") long accessTokenExpiration,
            @Value("${jwt.refresh-token-expiration}") long refreshTokenExpiration) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpiration = accessTokenExpiration;
        this.refreshTokenExpiration = refreshTokenExpiration;
    }

    /**
     * Access Token을 생성한다.
     *
     * <p>토큰에 포함되는 클레임: userId(subject), storeId, role, username</p>
     *
     * @param userId   사용자 ID
     * @param storeId  매장 ID
     * @param role     사용자 역할 (OWNER/MANAGER)
     * @param username 사용자명
     * @return 생성된 JWT Access Token 문자열
     */
    public String generateAccessToken(Long userId, Long storeId, String role, String username) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + accessTokenExpiration);

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("storeId", storeId)
                .claim("role", role)
                .claim("username", username)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(secretKey)
                .compact();
    }

    /**
     * Refresh Token을 생성한다.
     *
     * <p>Access Token과 달리 userId(subject)만 포함한다.</p>
     *
     * @param userId 사용자 ID
     * @return 생성된 JWT Refresh Token 문자열
     */
    public String generateRefreshToken(Long userId) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + refreshTokenExpiration);

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .issuedAt(now)
                .expiration(expiry)
                .signWith(secretKey)
                .compact();
    }

    /**
     * 토큰의 유효성을 검증한다.
     *
     * @param token 검증할 JWT 토큰
     * @return 유효하면 true, 만료/변조/형식 오류 시 false
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 토큰에서 전체 클레임을 추출한다.
     *
     * @param token JWT 토큰
     * @return 토큰의 Claims 객체
     */
    public Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /** 토큰에서 사용자 ID를 추출한다. */
    public Long getUserId(String token) {
        return Long.parseLong(getClaims(token).getSubject());
    }

    /** 토큰에서 매장 ID를 추출한다. */
    public Long getStoreId(String token) {
        return getClaims(token).get("storeId", Long.class);
    }

    /** 토큰에서 사용자 역할을 추출한다. */
    public String getRole(String token) {
        return getClaims(token).get("role", String.class);
    }

    /** 토큰에서 사용자명을 추출한다. */
    public String getUsername(String token) {
        return getClaims(token).get("username", String.class);
    }

    /** Refresh Token 만료 시간(밀리초)을 반환한다. */
    public long getRefreshTokenExpiration() {
        return refreshTokenExpiration;
    }
}
