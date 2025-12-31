package com.elnicabarberstudio.repository;

import com.elnicabarberstudio.model.BitacoraMovimientos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for BitacoraMovimientos entity.
 */
@Repository
public interface BitacoraMovimientosRepository extends JpaRepository<BitacoraMovimientos, Long> {

    // Find movement logs by user
    List<BitacoraMovimientos> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Find movement logs by model type
    List<BitacoraMovimientos> findByModelo(String modelo);

    // Find movement logs by model and model ID
    List<BitacoraMovimientos> findByModeloAndModeloId(String modelo, Long modeloId);

    // Find movement logs by action
    List<BitacoraMovimientos> findByAccion(String accion);

    // Find all movement logs ordered by date
    List<BitacoraMovimientos> findAllByOrderByCreatedAtDesc();

    // Find movement logs by date range
    @Query("SELECT b FROM BitacoraMovimientos b WHERE b.createdAt BETWEEN :start AND :end ORDER BY b.createdAt DESC")
    List<BitacoraMovimientos> findByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // Find recent movement logs (limit)
    @Query("SELECT b FROM BitacoraMovimientos b ORDER BY b.createdAt DESC LIMIT :limit")
    List<BitacoraMovimientos> findRecentMovements(@Param("limit") int limit);

    // Count movements by user
    long countByUserId(Long userId);

    // Count movements by model
    long countByModelo(String modelo);

    // Count movements by action
    long countByAccion(String accion);
}
