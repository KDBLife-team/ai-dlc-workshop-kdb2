package com.tableorder.auth.repository;

import com.tableorder.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Refresh Token에 대한 데이터 접근 리포지토리.
 *
 * <p>토큰 문자열로 조회하거나, 사용자 ID로 일괄 삭제(로그아웃)할 수 있다.</p>
 */
@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    /**
     * 토큰 문자열로 Refresh Token을 조회한다.
     *
     * @param token Refresh Token 문자열
     * @return 해당 토큰 엔티티 (없으면 Optional.empty)
     */
    Optional<RefreshToken> findByToken(String token);

    /**
     * 특정 사용자의 모든 Refresh Token을 삭제한다.
     * 로그아웃 시 사용된다.
     *
     * @param userId 사용자 ID
     */
    void deleteByUserId(Long userId);
}
