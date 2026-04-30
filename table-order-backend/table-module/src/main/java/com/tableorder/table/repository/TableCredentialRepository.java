package com.tableorder.table.repository;

import com.tableorder.table.entity.TableCredential;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TableCredentialRepository extends JpaRepository<TableCredential, Long> {

    Optional<TableCredential> findByTableId(Long tableId);

    Optional<TableCredential> findByStoreIdAndTableId(Long storeId, Long tableId);
}
