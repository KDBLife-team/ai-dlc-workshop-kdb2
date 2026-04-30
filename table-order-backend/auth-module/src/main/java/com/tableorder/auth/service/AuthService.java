package com.tableorder.auth.service;

import com.tableorder.auth.dto.LoginRequest;
import com.tableorder.auth.dto.RefreshRequest;
import com.tableorder.auth.dto.TokenResponse;
import com.tableorder.auth.entity.RefreshToken;
import com.tableorder.auth.jwt.JwtTokenProvider;
import com.tableorder.auth.repository.RefreshTokenRepository;
import com.tableorder.common.exception.BusinessException;
import com.tableorder.common.exception.ErrorCode;
import com.tableorder.store.entity.Store;
import com.tableorder.store.service.StoreService;
import com.tableorder.user.entity.User;
import com.tableorder.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final StoreService storeService;
    private final LoginAttemptService loginAttemptService;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public TokenResponse adminLogin(LoginRequest request) {
        loginAttemptService.checkLoginAttempt(request.getStoreCode(), request.getUsername());

        Store store = storeService.getStoreByCode(request.getStoreCode());

        User user = userRepository.findByStoreIdAndUsernameAndIsActiveTrue(store.getId(), request.getUsername())
                .orElseThrow(() -> {
                    loginAttemptService.recordFailedAttempt(request.getStoreCode(), request.getUsername());
                    return new BusinessException(ErrorCode.INVALID_CREDENTIALS);
                });

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            loginAttemptService.recordFailedAttempt(request.getStoreCode(), request.getUsername());
            int remaining = loginAttemptService.getRemainingAttempts(request.getStoreCode(), request.getUsername());
            throw new BusinessException(
                    ErrorCode.INVALID_CREDENTIALS.getCode(),
                    String.format("아이디 또는 비밀번호가 올바르지 않습니다. (남은 시도: %d회)", remaining),
                    ErrorCode.INVALID_CREDENTIALS.getHttpStatus()
            );
        }

        loginAttemptService.resetAttempts(request.getStoreCode(), request.getUsername());

        String accessToken = jwtTokenProvider.generateAccessToken(
                user.getId(), store.getId(), user.getRole().name(), user.getUsername());
        String refreshTokenValue = jwtTokenProvider.generateRefreshToken(user.getId());

        RefreshToken refreshToken = RefreshToken.builder()
                .userId(user.getId())
                .token(refreshTokenValue)
                .expiresAt(LocalDateTime.now().plusMillis(jwtTokenProvider.getRefreshTokenExpiration()))
                .createdAt(LocalDateTime.now())
                .build();
        refreshTokenRepository.save(refreshToken);

        log.info("Admin login successful: storeCode={}, username={}, role={}",
                request.getStoreCode(), user.getUsername(), user.getRole());

        return TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshTokenValue)
                .role(user.getRole().name())
                .storeId(store.getId())
                .storeName(store.getName())
                .username(user.getUsername())
                .build();
    }

    @Transactional
    public TokenResponse refreshToken(RefreshRequest request) {
        RefreshToken storedToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_TOKEN));

        if (storedToken.isExpired()) {
            refreshTokenRepository.delete(storedToken);
            throw new BusinessException(ErrorCode.TOKEN_EXPIRED);
        }

        User user = userRepository.findByIdAndIsActiveTrue(storedToken.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ACCOUNT_DISABLED));

        refreshTokenRepository.delete(storedToken);

        Store store = storeService.getStoreByCode(
                userRepository.findByIdAndIsActiveTrue(user.getId())
                        .map(u -> {
                            // storeId로 store 조회
                            return storeService.getStoreById(u.getStoreId());
                        })
                        .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND))
                        .getStoreCode()
        );

        String newAccessToken = jwtTokenProvider.generateAccessToken(
                user.getId(), user.getStoreId(), user.getRole().name(), user.getUsername());
        String newRefreshTokenValue = jwtTokenProvider.generateRefreshToken(user.getId());

        RefreshToken newRefreshToken = RefreshToken.builder()
                .userId(user.getId())
                .token(newRefreshTokenValue)
                .expiresAt(LocalDateTime.now().plusMillis(jwtTokenProvider.getRefreshTokenExpiration()))
                .createdAt(LocalDateTime.now())
                .build();
        refreshTokenRepository.save(newRefreshToken);

        return TokenResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshTokenValue)
                .role(user.getRole().name())
                .storeId(user.getStoreId())
                .storeName(store.getName())
                .username(user.getUsername())
                .build();
    }

    @Transactional
    public void logout(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
        log.info("User logged out: userId={}", userId);
    }
}
