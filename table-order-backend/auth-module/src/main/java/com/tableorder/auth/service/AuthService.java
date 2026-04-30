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

/**
 * 인증 비즈니스 로직을 처리하는 서비스.
 *
 * <p>관리자 로그인, 토큰 갱신(Token Rotation), 로그아웃 기능을 제공한다.</p>
 */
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

    /**
     * 관리자(OWNER/MANAGER) 로그인을 처리한다.
     *
     * <p>처리 흐름:</p>
     * <ol>
     *   <li>로그인 시도 제한 확인 (계정 잠금 여부)</li>
     *   <li>매장 코드로 매장 조회</li>
     *   <li>매장 ID + 사용자명으로 활성 사용자 조회</li>
     *   <li>비밀번호 BCrypt 검증</li>
     *   <li>로그인 성공 시 실패 횟수 초기화</li>
     *   <li>Access Token + Refresh Token 발급</li>
     *   <li>Refresh Token을 DB에 저장</li>
     * </ol>
     *
     * @param request 로그인 요청 (storeCode, username, password)
     * @return 토큰 응답 (accessToken, refreshToken, 사용자/매장 정보)
     * @throws BusinessException 인증 실패, 계정 잠금, 매장 미존재 시
     */
    @Transactional
    public TokenResponse adminLogin(LoginRequest request) {
        // 1. 로그인 시도 제한 확인 (잠금 상태이면 예외 발생)
        loginAttemptService.checkLoginAttempt(request.getStoreCode(), request.getUsername());

        // 2. 매장 코드로 활성 매장 조회
        Store store = storeService.getStoreByCode(request.getStoreCode());

        // 3. 매장 ID + 사용자명으로 활성 사용자 조회
        User user = userRepository.findByStoreIdAndUsernameAndIsActiveTrue(store.getId(), request.getUsername())
                .orElseThrow(() -> {
                    loginAttemptService.recordFailedAttempt(request.getStoreCode(), request.getUsername());
                    return new BusinessException(ErrorCode.INVALID_CREDENTIALS);
                });

        // 4. 비밀번호 검증
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            loginAttemptService.recordFailedAttempt(request.getStoreCode(), request.getUsername());
            int remaining = loginAttemptService.getRemainingAttempts(request.getStoreCode(), request.getUsername());
            throw new BusinessException(
                    ErrorCode.INVALID_CREDENTIALS.getCode(),
                    String.format("아이디 또는 비밀번호가 올바르지 않습니다. (남은 시도: %d회)", remaining),
                    ErrorCode.INVALID_CREDENTIALS.getHttpStatus()
            );
        }

        // 5. 로그인 성공 → 실패 횟수 초기화
        loginAttemptService.resetAttempts(request.getStoreCode(), request.getUsername());

        // 6. JWT 토큰 쌍 생성
        String accessToken = jwtTokenProvider.generateAccessToken(
                user.getId(), store.getId(), user.getRole().name(), user.getUsername());
        String refreshTokenValue = jwtTokenProvider.generateRefreshToken(user.getId());

        // 7. Refresh Token DB 저장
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

    /**
     * Refresh Token을 사용하여 새로운 토큰 쌍을 발급한다 (Token Rotation).
     *
     * <p>처리 흐름:</p>
     * <ol>
     *   <li>전달받은 Refresh Token으로 DB 조회</li>
     *   <li>토큰 만료 여부 확인</li>
     *   <li>사용자 활성 상태 확인</li>
     *   <li>기존 Refresh Token 삭제</li>
     *   <li>새로운 Access Token + Refresh Token 발급</li>
     * </ol>
     *
     * @param request Refresh Token을 포함한 요청
     * @return 새로운 토큰 응답
     * @throws BusinessException 토큰 무효, 만료, 사용자 비활성 시
     */
    @Transactional
    public TokenResponse refreshToken(RefreshRequest request) {
        // 1. DB에서 Refresh Token 조회
        RefreshToken storedToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_TOKEN));

        // 2. 토큰 만료 확인
        if (storedToken.isExpired()) {
            refreshTokenRepository.delete(storedToken);
            throw new BusinessException(ErrorCode.TOKEN_EXPIRED);
        }

        // 3. 사용자 활성 상태 확인
        User user = userRepository.findByIdAndIsActiveTrue(storedToken.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ACCOUNT_DISABLED));

        // 4. 기존 Refresh Token 삭제 (Token Rotation)
        refreshTokenRepository.delete(storedToken);

        // 5. 매장 정보 조회
        Store store = storeService.getStoreByCode(
                userRepository.findByIdAndIsActiveTrue(user.getId())
                        .map(u -> {
                            return storeService.getStoreById(u.getStoreId());
                        })
                        .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND))
                        .getStoreCode()
        );

        // 6. 새로운 토큰 쌍 생성
        String newAccessToken = jwtTokenProvider.generateAccessToken(
                user.getId(), user.getStoreId(), user.getRole().name(), user.getUsername());
        String newRefreshTokenValue = jwtTokenProvider.generateRefreshToken(user.getId());

        // 7. 새 Refresh Token DB 저장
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

    /**
     * 사용자를 로그아웃 처리한다.
     *
     * <p>해당 사용자의 모든 Refresh Token을 DB에서 삭제한다.</p>
     *
     * @param userId 로그아웃할 사용자 ID
     */
    @Transactional
    public void logout(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
        log.info("User logged out: userId={}", userId);
    }
}
