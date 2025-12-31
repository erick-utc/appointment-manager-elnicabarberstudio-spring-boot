package com.elnicabarberstudio.repository;

import com.elnicabarberstudio.model.Horarios;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;

/**
 * Repository interface for Horarios entity.
 */
@Repository
public interface HorariosRepository extends JpaRepository<Horarios, Long> {

    // Find all schedules for a specific user
    List<Horarios> findByUserId(Long userId);

    // Find schedules ordered by user and start time
    List<Horarios> findByUserIdOrderByInicioAsc(Long userId);

    // Find schedules that include a specific day
    @Query("SELECT h FROM Horarios h WHERE function('JSON_CONTAINS', h.dias, CONCAT('\"', :day, '\"'), '$') = 1")
    List<Horarios> findByDay(@Param("day") String day);

    // Find schedules for a user on a specific day
    @Query("SELECT h FROM Horarios h WHERE h.userId = :userId AND function('JSON_CONTAINS', h.dias, CONCAT('\"', :day, '\"'), '$') = 1")
    List<Horarios> findByUserIdAndDay(@Param("userId") Long userId, @Param("day") String day);

    // Find schedules that start after a specific time
    List<Horarios> findByInicioGreaterThanEqual(LocalTime startTime);

    // Find schedules that end before a specific time
    List<Horarios> findByFinLessThanEqual(LocalTime endTime);

    // Find schedules within a time range
    @Query("SELECT h FROM Horarios h WHERE h.inicio >= :startTime AND h.fin <= :endTime")
    List<Horarios> findByTimeRange(@Param("startTime") LocalTime startTime, @Param("endTime") LocalTime endTime);

    // Delete all schedules for a user
    void deleteByUserId(Long userId);
}
