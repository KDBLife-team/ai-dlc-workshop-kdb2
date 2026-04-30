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

@Slf4j
@Service
@RequiredArgsConstructor
public class LoginAttemptService {

    private final LoginAttemptRepository loginAttemptRepository;

    @Value("${login.max-attempts}")
    private int maxAttempts;

    @Value("${login.lock-duration-minutes}")
    private int lockDurationMinutes;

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

    @Transactional
    public void resetAttempts(String storeCode, String username) {
        loginAttemptRepository.findByStoreCodeAndUsername(storeCode, username)
                .ifPresent(attempt -> {
                    attempt.resetAttempts();
                    loginAttemptRepository.save(attempt);
                });
    }

    public int getRemainingAttempts(String storeCode, String username) {
        return loginAttemptRepository.findByStoreCodeAndUsername(storeCode, username)
                .map(attempt -> Math.max(0, maxAttempts - attempt.getAttemptCount()))
                .orElse(maxAttempts);
    }
}
