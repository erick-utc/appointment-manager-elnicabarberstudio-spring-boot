package com.elnicabarberstudio.repository;

import com.elnicabarberstudio.model.Descansos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;

/**
 * Repository interface for Descansos entity.
 */
@Repository
public interface DescansosRepository extends JpaRepository<Descansos, Long> {

    // Find all breaks for a specific user
    List<Descansos> findByUserId(Long userId);

    // Find breaks ordered by user and start time
    List<Descansos> findByUserIdOrderByInicioAsc(Long userId);

    // Find breaks that include a specific day
    @Query("SELECT d FROM Descansos d WHERE function('JSON_CONTAINS', d.dias, CONCAT('\"', :day, '\"'), '$') = 1")
    List<Descansos> findByDay(@Param("day") String day);

    // Find breaks for a user on a specific day
    @Query("SELECT d FROM Descansos d WHERE d.userId = :userId AND function('JSON_CONTAINS', d.dias, CONCAT('\"', :day, '\"'), '$') = 1")
    List<Descansos> findByUserIdAndDay(@Param("userId") Long userId, @Param("day") String day);

    // Find breaks that start after a specific time
    List<Descansos> findByInicioGreaterThanEqual(LocalTime startTime);

    // Find breaks that end before a specific time
    List<Descansos> findByFinLessThanEqual(LocalTime endTime);

    // Find breaks within a time range
    @Query("SELECT d FROM Descansos d WHERE d.inicio >= :startTime AND d.fin <= :endTime")
    List<Descansos> findByTimeRange(@Param("startTime") LocalTime startTime, @Param("endTime") LocalTime endTime);

    // Delete all breaks for a user
    void deleteByUserId(Long userId);
}
