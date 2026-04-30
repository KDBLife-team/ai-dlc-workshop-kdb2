package com.tableorder.auth.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * JWT Refresh Token 엔티티.
 *
 * <p>사용자별로 발급된 Refresh Token을 DB에 저장하여 관리한다.
 * 토큰 갱신(Token Rotation) 시 기존 토큰은 삭제되고 새 토큰이 생성된다.</p>
 *
 * <p>테이블: {@code refresh_tokens}</p>
 */
@Entity
@Table(name = "refresh_tokens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 토큰 소유 사용자 ID (users.id 참조) */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** Refresh Token 문자열 (JWT 형식) */
    @Column(name = "token", length = 500, unique = true, nullable = false)
    private String token;

    /** 토큰 만료 일시 */
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    /** 토큰 생성 일시 */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /**
     * 토큰이 만료되었는지 확인한다.
     *
     * @return 만료 일시가 현재 시각 이전이면 true
     */
    public boolean isExpired() {
        return expiresAt.isBefore(LocalDateTime.now());
    }
}
