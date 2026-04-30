package com.tableorder.menu.repository;

import com.tableorder.menu.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 카테고리 데이터 접근 리포지토리.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /** 매장 ID로 활성 카테고리를 정렬 순서대로 조회한다. */
    List<Category> findByStoreIdAndIsActiveTrueOrderBySortOrderAsc(Long storeId);

    /** 카테고리 ID와 매장 ID로 활성 카테고리를 조회한다. */
    Optional<Category> findByIdAndStoreIdAndIsActiveTrue(Long id, Long storeId);
}
