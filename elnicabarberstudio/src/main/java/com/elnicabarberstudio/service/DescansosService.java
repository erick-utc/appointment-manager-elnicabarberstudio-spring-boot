package com.elnicabarberstudio.service;

import com.elnicabarberstudio.model.Descansos;
import com.elnicabarberstudio.repository.DescansosRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for Descansos business logic.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DescansosService {

    private final DescansosRepository descansosRepository;

    /**
     * Create a new break
     */
    public Descansos createDescanso(Descansos descanso) {
        log.info("Creating new break for user ID: {}", descanso.getUserId());
        return descansosRepository.save(descanso);
    }

    /**
     * Get break by ID
     */
    @Transactional(readOnly = true)
    public Optional<Descansos> getDescansoById(Long id) {
        return descansosRepository.findById(id);
    }

    /**
     * Get all breaks
     */
    @Transactional(readOnly = true)
    public List<Descansos> getAllDescansos() {
        return descansosRepository.findAll();
    }

    /**
     * Get breaks by user ID
     */
    @Transactional(readOnly = true)
    public List<Descansos> getDescansosByUserId(Long userId) {
        return descansosRepository.findByUserId(userId);
    }

    /**
     * Get breaks by user ID ordered by start time
     */
    @Transactional(readOnly = true)
    public List<Descansos> getDescansosByUserIdOrderByInicio(Long userId) {
        return descansosRepository.findByUserIdOrderByInicioAsc(userId);
    }

    /**
     * Get breaks by day
     */
    @Transactional(readOnly = true)
    public List<Descansos> getDescansosByDay(String day) {
        return descansosRepository.findByDay(day);
    }

    /**
     * Get breaks by user and day
     */
    @Transactional(readOnly = true)
    public List<Descansos> getDescansosByUserIdAndDay(Long userId, String day) {
        return descansosRepository.findByUserIdAndDay(userId, day);
    }

    /**
     * Get breaks starting after a specific time
     */
    @Transactional(readOnly = true)
    public List<Descansos> getDescansosStartingAfter(LocalTime startTime) {
        return descansosRepository.findByInicioGreaterThanEqual(startTime);
    }

    /**
     * Get breaks ending before a specific time
     */
    @Transactional(readOnly = true)
    public List<Descansos> getDescansosEndingBefore(LocalTime endTime) {
        return descansosRepository.findByFinLessThanEqual(endTime);
    }

    /**
     * Get breaks within a time range
     */
    @Transactional(readOnly = true)
    public List<Descansos> getDescansosByTimeRange(LocalTime startTime, LocalTime endTime) {
        return descansosRepository.findByTimeRange(startTime, endTime);
    }

    /**
     * Update an existing break
     */
    public Descansos updateDescanso(Long id, Descansos descansoDetails) {
        log.info("Updating break with ID: {}", id);
        Descansos descanso = descansosRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Break not found with id: " + id));

        descanso.setUserId(descansoDetails.getUserId());
        descanso.setDias(descansoDetails.getDias());
        descanso.setInicio(descansoDetails.getInicio());
        descanso.setFin(descansoDetails.getFin());

        return descansosRepository.save(descanso);
    }

    /**
     * Delete a break
     */
    public void deleteDescanso(Long id) {
        log.info("Deleting break with ID: {}", id);
        descansosRepository.deleteById(id);
    }

    /**
     * Delete all breaks for a user
     */
    public void deleteDescansosByUserId(Long userId) {
        log.info("Deleting all breaks for user ID: {}", userId);
        descansosRepository.deleteByUserId(userId);
    }
}
