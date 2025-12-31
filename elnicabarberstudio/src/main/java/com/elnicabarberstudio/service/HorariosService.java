package com.elnicabarberstudio.service;

import com.elnicabarberstudio.model.Horarios;
import com.elnicabarberstudio.repository.HorariosRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for Horarios business logic.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class HorariosService {

    private final HorariosRepository horariosRepository;

    /**
     * Create a new schedule
     */
    public Horarios createHorario(Horarios horario) {
        log.info("Creating new schedule for user ID: {}", horario.getUserId());
        return horariosRepository.save(horario);
    }

    /**
     * Get schedule by ID
     */
    @Transactional(readOnly = true)
    public Optional<Horarios> getHorarioById(Long id) {
        return horariosRepository.findById(id);
    }

    /**
     * Get all schedules
     */
    @Transactional(readOnly = true)
    public List<Horarios> getAllHorarios() {
        return horariosRepository.findAll();
    }

    /**
     * Get schedules by user ID
     */
    @Transactional(readOnly = true)
    public List<Horarios> getHorariosByUserId(Long userId) {
        return horariosRepository.findByUserId(userId);
    }

    /**
     * Get schedules by user ID ordered by start time
     */
    @Transactional(readOnly = true)
    public List<Horarios> getHorariosByUserIdOrderByInicio(Long userId) {
        return horariosRepository.findByUserIdOrderByInicioAsc(userId);
    }

    /**
     * Get schedules by day
     */
    @Transactional(readOnly = true)
    public List<Horarios> getHorariosByDay(String day) {
        return horariosRepository.findByDay(day);
    }

    /**
     * Get schedules by user and day
     */
    @Transactional(readOnly = true)
    public List<Horarios> getHorariosByUserIdAndDay(Long userId, String day) {
        return horariosRepository.findByUserIdAndDay(userId, day);
    }

    /**
     * Get schedules starting after a specific time
     */
    @Transactional(readOnly = true)
    public List<Horarios> getHorariosStartingAfter(LocalTime startTime) {
        return horariosRepository.findByInicioGreaterThanEqual(startTime);
    }

    /**
     * Get schedules ending before a specific time
     */
    @Transactional(readOnly = true)
    public List<Horarios> getHorariosEndingBefore(LocalTime endTime) {
        return horariosRepository.findByFinLessThanEqual(endTime);
    }

    /**
     * Get schedules within a time range
     */
    @Transactional(readOnly = true)
    public List<Horarios> getHorariosByTimeRange(LocalTime startTime, LocalTime endTime) {
        return horariosRepository.findByTimeRange(startTime, endTime);
    }

    /**
     * Update an existing schedule
     */
    public Horarios updateHorario(Long id, Horarios horarioDetails) {
        log.info("Updating schedule with ID: {}", id);
        Horarios horario = horariosRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found with id: " + id));

        horario.setUserId(horarioDetails.getUserId());
        horario.setDias(horarioDetails.getDias());
        horario.setInicio(horarioDetails.getInicio());
        horario.setFin(horarioDetails.getFin());

        return horariosRepository.save(horario);
    }

    /**
     * Delete a schedule
     */
    public void deleteHorario(Long id) {
        log.info("Deleting schedule with ID: {}", id);
        horariosRepository.deleteById(id);
    }

    /**
     * Delete all schedules for a user
     */
    public void deleteHorariosByUserId(Long userId) {
        log.info("Deleting all schedules for user ID: {}", userId);
        horariosRepository.deleteByUserId(userId);
    }
}
