package com.elnicabarberstudio.repository;

import com.elnicabarberstudio.model.Citas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Citas (Appointments) entity.
 */
@Repository
public interface CitasRepository extends JpaRepository<Citas, Long> {

    // Find cita by ID with explicit LEFT JOIN FETCH for all relationships
    @Query("SELECT DISTINCT c FROM Citas c " +
           "LEFT JOIN FETCH c.cliente " +
           "LEFT JOIN FETCH c.barbero " +
           "LEFT JOIN FETCH c.paquete " +
           "WHERE c.id = :id")
    Optional<Citas> findById(@Param("id") Long id);

    // Find appointments by client
    List<Citas> findByClienteId(Long clienteId);

    // Find appointments by barber
    List<Citas> findByBarberoId(Long barberoId);

    // Find appointments by package
    List<Citas> findByPaqueteId(Long paqueteId);

    // Find appointments by date
    List<Citas> findByFecha(LocalDate fecha);

    // Find appointments by date range
    @Query("SELECT c FROM Citas c WHERE c.fecha BETWEEN :startDate AND :endDate ORDER BY c.fecha, c.hora")
    List<Citas> findByFechaBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // Find appointments by barber and date
    @Query("SELECT c FROM Citas c WHERE c.barberoId = :barberoId AND c.fecha = :fecha ORDER BY c.hora")
    List<Citas> findByBarberoIdAndFecha(@Param("barberoId") Long barberoId, @Param("fecha") LocalDate fecha);

    // Find appointments by client and date range
    @Query("SELECT c FROM Citas c WHERE c.clienteId = :clienteId AND c.fecha BETWEEN :startDate AND :endDate ORDER BY c.fecha, c.hora")
    List<Citas> findByClienteIdAndFechaBetween(@Param("clienteId") Long clienteId, 
                                                 @Param("startDate") LocalDate startDate, 
                                                 @Param("endDate") LocalDate endDate);

    // Find appointments by barber and date range
    @Query("SELECT c FROM Citas c WHERE c.barberoId = :barberoId AND c.fecha BETWEEN :startDate AND :endDate ORDER BY c.fecha, c.hora")
    List<Citas> findByBarberoIdAndFechaBetween(@Param("barberoId") Long barberoId, 
                                                 @Param("startDate") LocalDate startDate, 
                                                 @Param("endDate") LocalDate endDate);

    // Find today's appointments
    @Query("SELECT c FROM Citas c WHERE c.fecha = CURRENT_DATE ORDER BY c.hora")
    List<Citas> findTodaysAppointments();

    // Find today's appointments for a specific barber
    @Query("SELECT c FROM Citas c WHERE c.barberoId = :barberoId AND c.fecha = CURRENT_DATE ORDER BY c.hora")
    List<Citas> findTodaysAppointmentsByBarbero(@Param("barberoId") Long barberoId);

    // Find upcoming appointments (from today onwards)
    @Query("SELECT c FROM Citas c WHERE c.fecha >= CURRENT_DATE ORDER BY c.fecha, c.hora")
    List<Citas> findUpcomingAppointments();

    // Find past appointments
    @Query("SELECT c FROM Citas c WHERE c.fecha < CURRENT_DATE ORDER BY c.fecha DESC, c.hora DESC")
    List<Citas> findPastAppointments();

    // Find appointments by day of week
    List<Citas> findByDia(String dia);

    // Check if a time slot is available for a barber
    @Query("SELECT COUNT(c) > 0 FROM Citas c WHERE c.barberoId = :barberoId AND c.fecha = :fecha AND c.hora = :hora")
    boolean existsByBarberoIdAndFechaAndHora(@Param("barberoId") Long barberoId, 
                                              @Param("fecha") LocalDate fecha, 
                                              @Param("hora") LocalTime hora);

    // Count appointments by barber
    @Query("SELECT COUNT(c) FROM Citas c WHERE c.barberoId = :barberoId")
    long countByBarberoId(@Param("barberoId") Long barberoId);

    // Count appointments by client
    @Query("SELECT COUNT(c) FROM Citas c WHERE c.clienteId = :clienteId")
    long countByClienteId(@Param("clienteId") Long clienteId);

    // Delete appointments by client
    void deleteByClienteId(Long clienteId);

    // Delete appointments by barber
    void deleteByBarberoId(Long barberoId);
}
