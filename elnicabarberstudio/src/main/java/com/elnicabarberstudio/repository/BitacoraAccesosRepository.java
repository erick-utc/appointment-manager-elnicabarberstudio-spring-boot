package com.elnicabarberstudio.repository;

import com.elnicabarberstudio.model.BitacoraAccesos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for BitacoraAccesos entity.
 */
@Repository
public interface BitacoraAccesosRepository extends JpaRepository<BitacoraAccesos, Long> {

    // Find access logs by user
    List<BitacoraAccesos> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Find access logs by action type
    List<BitacoraAccesos> findByAccion(String accion);

    // Find all access logs ordered by date
    List<BitacoraAccesos> findAllByOrderByCreatedAtDesc();

    // Find access logs by date range
    @Query("SELECT b FROM BitacoraAccesos b WHERE b.createdAt BETWEEN :start AND :end ORDER BY b.createdAt DESC")
    List<BitacoraAccesos> findByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // Find recent access logs (limit)
    @Query("SELECT b FROM BitacoraAccesos b ORDER BY b.createdAt DESC LIMIT :limit")
    List<BitacoraAccesos> findRecentAccesses(@Param("limit") int limit);

    // Count accesses by user
    long countByUserId(Long userId);

    // Count accesses by action
    long countByAccion(String accion);
}
