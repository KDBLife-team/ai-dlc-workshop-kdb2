package com.tableorder.auth.service;

import com.tableorder.auth.entity.LoginAttempt;
import com.tableorder.auth.repository.LoginAttemptRepository;
import com.tableorder.common.exception.BusinessException;
import com.tableorder.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 로그인 시도 제한(Brute Force 방어) 서비스.
 *
 * <p>매장 코드 + 사용자명 조합별로 로그인 실패 횟수를 추적하고,
 * 최대 시도 횟수 초과 시 일정 시간 동안 계정을 잠근다.</p>
 *
 * <p>설정값 (application.yml):</p>
 * <ul>
 *   <li>{@code login.max-attempts} - 최대 허용 실패 횟수 (기본: 5)</li>
 *   <li>{@code login.lock-duration-minutes} - 잠금 지속 시간 (기본: 30분)</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoginAttemptService {

    private final LoginAttemptRepository loginAttemptRepository;

    /** 최대 로그인 시도 허용 횟수 */
    @Value("${login.max-attempts}")
    private int maxAttempts;

    /** 계정 잠금 지속 시간 (분) */
    @Value("${login.lock-duration-minutes}")
    private int lockDurationMinutes;

    /**
     * 로그인 시도 전 계정 잠금 상태를 확인한다.
     * 잠금 상태이면 남은 잠금 시간과 함께 예외를 발생시킨다.
     *
     * @param storeCode 매장 코드
     * @param username  사용자명
     * @throws BusinessException 계정이 잠금 상태인 경우 (ACCOUNT_LOCKED)
     */
    @Transactional(readOnly = true)
    public void checkLoginAttempt(String storeCode, String username) {
        loginAttemptRepository.findByStoreCodeAndUsername(storeCode, username)
                .ifPresent(attempt -> {
                    if (attempt.isLocked()) {
                        long remainingMinutes = Duration.between(LocalDateTime.now(), attempt.getLockedUntil()).toMinutes() + 1;
                        throw new BusinessException(
                                ErrorCode.ACCOUNT_LOCKED.getCode(),
                                String.format("계정이 잠겼습니다. %d분 후 다시 시도해 주세요.", remainingMinutes),
                                ErrorCode.ACCOUNT_LOCKED.getHttpStatus()
                        );
                    }
                });
    }

    /**
     * 로그인 실패를 기록한다.
     * 최대 시도 횟수에 도달하면 계정을 잠근다.
     *
     * @param storeCode 매장 코드
     * @param username  사용자명
     */
    @Transactional
    public void recordFailedAttempt(String storeCode, String username) {
        LoginAttempt attempt = loginAttemptRepository.findByStoreCodeAndUsername(storeCode, username)
                .orElseGet(() -> LoginAttempt.builder()
                        .storeCode(storeCode)
                        .username(username)
                        .build());

        attempt.incrementAttempts(maxAttempts, lockDurationMinutes);
        loginAttemptRepository.save(attempt);

        int remaining = maxAttempts - attempt.getAttemptCount();
        if (remaining > 0) {
            log.warn("Failed login attempt: storeCode={}, username={}, remaining={}", storeCode, username, remaining);
        } else {
            log.warn("Account locked: storeCode={}, username={}, lockedUntil={}", storeCode, username, attempt.getLockedUntil());
        }
    }

    /**
     * 로그인 성공 시 실패 횟수를 초기화한다.
     *
     * @param storeCode 매장 코드
     * @param username  사용자명
     */
    @Transactional
    public void resetAttempts(String storeCode, String username) {
        loginAttemptRepository.findByStoreCodeAndUsername(storeCode, username)
                .ifPresent(attempt -> {
                    attempt.resetAttempts();
                    loginAttemptRepository.save(attempt);
                });
    }

    /**
     * 남은 로그인 시도 횟수를 반환한다.
     *
     * @param storeCode 매장 코드
     * @param username  사용자명
     * @return 남은 시도 횟수 (기록이 없으면 최대 시도 횟수 반환)
     */
    public int getRemainingAttempts(String storeCode, String username) {
        return loginAttemptRepository.findByStoreCodeAndUsername(storeCode, username)
                .map(attempt -> Math.max(0, maxAttempts - attempt.getAttemptCount()))
                .orElse(maxAttempts);
    }
}
