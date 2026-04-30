package com.tableorder.user.repository;

import com.tableorder.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 사용자 데이터 접근 리포지토리.
 *
 * <p>매장별 사용자 조회, 중복 확인 등의 메서드를 제공한다.</p>
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 매장 ID와 사용자명으로 활성 사용자를 조회한다.
     * 주로 로그인 시 사용자 인증에 사용된다.
     *
     * @param storeId  매장 ID
     * @param username 사용자명
     * @return 활성 사용자 (없으면 Optional.empty)
     */
    Optional<User> findByStoreIdAndUsernameAndIsActiveTrue(Long storeId, String username);

    /**
     * 매장 ID와 역할로 활성 사용자 목록을 조회한다.
     * 주로 매니저 목록 조회에 사용된다.
     *
     * @param storeId 매장 ID
     * @param role    사용자 역할 (OWNER/MANAGER)
     * @return 해당 역할의 활성 사용자 목록
     */
    List<User> findByStoreIdAndRoleAndIsActiveTrue(Long storeId, User.UserRole role);

    /**
     * 매장 내 사용자명 중복 여부를 확인한다.
     *
     * @param storeId  매장 ID
     * @param username 확인할 사용자명
     * @return 중복이면 true
     */
    boolean existsByStoreIdAndUsername(Long storeId, String username);

    /**
     * 사용자 ID로 활성 사용자를 조회한다.
     *
     * @param id 사용자 ID
     * @return 활성 사용자 (없으면 Optional.empty)
     */
    Optional<User> findByIdAndIsActiveTrue(Long id);
}
