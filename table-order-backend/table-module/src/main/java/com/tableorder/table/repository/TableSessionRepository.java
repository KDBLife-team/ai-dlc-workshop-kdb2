package com.tableorder.table.repository;

import com.tableorder.table.entity.TableSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface TableSessionRepository extends JpaRepository<TableSession, Long> {

    Optional<TableSession> findByTableIdAndStatus(Long tableId, TableSession.SessionStatus status);

    Optional<TableSession> findBySessionUuid(String sessionUuid);

    @Query("SELECT s FROM TableSession s WHERE s.storeId = :storeId " +
            "AND s.status IN ('COMPLETED', 'EXPIRED') " +
            "AND s.completedAt BETWEEN :from AND :to " +
            "ORDER BY s.completedAt DESC")
    Page<TableSession> findCompletedSessionsByStoreAndDateRange(
            @Param("storeId") Long storeId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable);

    @Query("SELECT s FROM TableSession s WHERE s.storeId = :storeId " +
            "AND s.tableId = :tableId " +
            "AND s.status IN ('COMPLETED', 'EXPIRED') " +
            "AND s.completedAt BETWEEN :from AND :to " +
            "ORDER BY s.completedAt DESC")
    Page<TableSession> findCompletedSessionsByStoreAndTableAndDateRange(
            @Param("storeId") Long storeId,
            @Param("tableId") Long tableId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable);
}
