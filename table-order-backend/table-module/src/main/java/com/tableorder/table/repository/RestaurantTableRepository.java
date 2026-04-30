package com.tableorder.table.repository;

import com.tableorder.table.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {

    List<RestaurantTable> findByStoreIdAndIsActiveTrueOrderByTableNumber(Long storeId);

    Optional<RestaurantTable> findByStoreIdAndTableNumberAndIsActiveTrue(Long storeId, Integer tableNumber);

    Optional<RestaurantTable> findByIdAndStoreIdAndIsActiveTrue(Long id, Long storeId);

    boolean existsByStoreIdAndTableNumber(Long storeId, Integer tableNumber);
}
