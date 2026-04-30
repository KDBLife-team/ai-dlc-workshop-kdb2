package com.tableorder.menu.repository;

import com.tableorder.menu.entity.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 메뉴 데이터 접근 리포지토리.
 */
@Repository
public interface MenuRepository extends JpaRepository<Menu, Long> {

    /** 매장 ID와 카테고리 ID로 활성 메뉴를 정렬 순서대로 조회한다. */
    List<Menu> findByStoreIdAndCategoryIdAndIsActiveTrueOrderBySortOrderAsc(Long storeId, Long categoryId);

    /** 매장 ID로 활성 메뉴를 정렬 순서대로 조회한다. */
    List<Menu> findByStoreIdAndIsActiveTrueOrderBySortOrderAsc(Long storeId);

    /** 메뉴 ID와 매장 ID로 활성 메뉴를 조회한다. */
    Optional<Menu> findByIdAndStoreIdAndIsActiveTrue(Long id, Long storeId);

    /** 매장 ID와 카테고리 ID로 활성 메뉴 수를 조회한다. */
    int countByStoreIdAndCategoryIdAndIsActiveTrue(Long storeId, Long categoryId);
}
