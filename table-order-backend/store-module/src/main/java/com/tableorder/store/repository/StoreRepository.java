package com.tableorder.store.repository;

import com.tableorder.store.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 매장 데이터 접근 리포지토리.
 *
 * <p>매장 코드 또는 ID로 활성 매장을 조회하는 메서드를 제공한다.</p>
 */
@Repository
public interface StoreRepository extends JpaRepository<Store, Long> {

    /**
     * 매장 코드로 활성 매장을 조회한다.
     *
     * @param storeCode 매장 고유 코드
     * @return 활성 매장 (없으면 Optional.empty)
     */
    Optional<Store> findByStoreCodeAndIsActiveTrue(String storeCode);

    /**
     * 매장 ID로 활성 매장을 조회한다.
     *
     * @param id 매장 ID
     * @return 활성 매장 (없으면 Optional.empty)
     */
    Optional<Store> findByIdAndIsActiveTrue(Long id);

    /**
     * 매장 코드의 존재 여부를 확인한다.
     *
     * @param storeCode 매장 고유 코드
     * @return 존재하면 true
     */
    boolean existsByStoreCode(String storeCode);
}
