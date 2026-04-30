package com.tableorder.auth.repository;

import com.tableorder.auth.entity.LoginAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 로그인 시도 기록에 대한 데이터 접근 리포지토리.
 *
 * <p>매장 코드와 사용자명 조합으로 로그인 시도 이력을 조회한다.</p>
 */
@Repository
public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {

    /**
     * 매장 코드와 사용자명으로 로그인 시도 기록을 조회한다.
     *
     * @param storeCode 매장 코드
     * @param username  사용자명
     * @return 로그인 시도 기록 (없으면 Optional.empty)
     */
    Optional<LoginAttempt> findByStoreCodeAndUsername(String storeCode, String username);
}
