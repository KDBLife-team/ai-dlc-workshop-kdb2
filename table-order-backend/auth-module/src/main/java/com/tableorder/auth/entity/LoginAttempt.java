package com.tableorder.auth.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 로그인 시도 추적 엔티티.
 *
 * <p>매장 코드 + 사용자명 조합별로 로그인 실패 횟수를 기록하고,
 * 최대 시도 횟수 초과 시 계정을 일시적으로 잠근다.</p>
 *
 * <p>테이블: {@code login_attempts}</p>
 */
@Entity
@Table(name = "login_attempts", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"store_code", "username"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 로그인 시도한 사용자명 */
    @Column(name = "username", length = 50, nullable = false)
    private String username;

    /** 로그인 시도한 매장 코드 */
    @Column(name = "store_code", length = 50, nullable = false)
    private String storeCode;

    /** 연속 로그인 실패 횟수 */
    @Column(name = "attempt_count", nullable = false)
    @Builder.Default
    private Integer attemptCount = 0;

    /** 마지막 로그인 시도 일시 */
    @Column(name = "last_attempt_at")
    private LocalDateTime lastAttemptAt;

    /** 계정 잠금 해제 일시 (null이면 잠금 상태 아님) */
    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    /**
     * 현재 계정이 잠금 상태인지 확인한다.
     *
     * @return 잠금 해제 시각이 현재 시각 이후이면 true
     */
    public boolean isLocked() {
        return lockedUntil != null && lockedUntil.isAfter(LocalDateTime.now());
    }

    /**
     * 로그인 실패 횟수를 1 증가시키고, 최대 시도 횟수에 도달하면 계정을 잠근다.
     *
     * @param maxAttempts        최대 허용 시도 횟수
     * @param lockDurationMinutes 잠금 지속 시간 (분)
     */
    public void incrementAttempts(int maxAttempts, int lockDurationMinutes) {
        this.attemptCount++;
        this.lastAttemptAt = LocalDateTime.now();
        if (this.attemptCount >= maxAttempts) {
            this.lockedUntil = LocalDateTime.now().plusMinutes(lockDurationMinutes);
        }
    }

    /**
     * 로그인 성공 시 실패 횟수와 잠금 상태를 초기화한다.
     */
    public void resetAttempts() {
        this.attemptCount = 0;
        this.lockedUntil = null;
    }
}
