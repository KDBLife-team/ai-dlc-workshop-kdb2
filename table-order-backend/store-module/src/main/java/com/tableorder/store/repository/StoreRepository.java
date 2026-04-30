package com.tableorder.store.repository;

import com.tableorder.store.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StoreRepository extends JpaRepository<Store, Long> {

    Optional<Store> findByStoreCodeAndIsActiveTrue(String storeCode);

    Optional<Store> findByIdAndIsActiveTrue(Long id);

    boolean existsByStoreCode(String storeCode);
}
