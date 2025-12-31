package com.elnicabarberstudio.service;

import com.elnicabarberstudio.event.CitaChangedEvent;
import com.elnicabarberstudio.event.UserChangedEvent;
import com.elnicabarberstudio.model.Citas;
import com.elnicabarberstudio.model.User;
import com.elnicabarberstudio.repository.CitasRepository;
import com.elnicabarberstudio.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service to sync changes from Laravel webapp by polling the database
 * This is a fallback mechanism in case Laravel fails to call the sync API
 * Checks for new/updated/deleted citas and users periodically
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DatabaseSyncService {

    private final CitasRepository citasRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    // Track last known IDs to detect new records
    private Set<Long> lastKnownCitaIds = new java.util.HashSet<>();
    private Set<Long> lastKnownUserIds = new java.util.HashSet<>();
    
    // Track last update times for detecting modifications
    private Map<Long, LocalDateTime> citaUpdateTimes = new HashMap<>();
    private Map<Long, LocalDateTime> userUpdateTimes = new HashMap<>();

    /**
     * Poll database every 30 seconds to check for changes from Laravel
     * This runs in background and detects changes even if sync API wasn't called
     */
    @Scheduled(fixedDelay = 30000, initialDelay = 60000)
    @Transactional(readOnly = true)
    public void syncCitasFromDatabase() {
        try {
            List<Citas> allCitas = citasRepository.findAll();
            Set<Long> currentCitaIds = allCitas.stream()
                    .map(Citas::getId)
                    .collect(Collectors.toSet());

            // Detect new citas
            Set<Long> newCitaIds = new java.util.HashSet<>(currentCitaIds);
            newCitaIds.removeAll(lastKnownCitaIds);
            
            for (Long citaId : newCitaIds) {
                Citas cita = allCitas.stream()
                        .filter(c -> c.getId().equals(citaId))
                        .findFirst()
                        .orElse(null);
                if (cita != null) {
                    log.info("Detected new cita from database sync: ID {}", citaId);
                    eventPublisher.publishEvent(new CitaChangedEvent(this, cita, CitaChangedEvent.ChangeType.CREATED));
                }
            }

            // Detect updated citas
            for (Citas cita : allCitas) {
                LocalDateTime lastKnownUpdate = citaUpdateTimes.get(cita.getId());
                if (lastKnownUpdate != null && cita.getUpdatedAt() != null && 
                    cita.getUpdatedAt().isAfter(lastKnownUpdate)) {
                    log.info("Detected updated cita from database sync: ID {}", cita.getId());
                    eventPublisher.publishEvent(new CitaChangedEvent(this, cita, CitaChangedEvent.ChangeType.UPDATED));
                }
            }

            // Detect deleted citas
            Set<Long> deletedCitaIds = new java.util.HashSet<>(lastKnownCitaIds);
            deletedCitaIds.removeAll(currentCitaIds);
            
            for (Long citaId : deletedCitaIds) {
                log.info("Detected deleted cita from database sync: ID {}", citaId);
                Citas cita = new Citas();
                cita.setId(citaId);
                eventPublisher.publishEvent(new CitaChangedEvent(this, cita, CitaChangedEvent.ChangeType.DELETED));
            }

            // Update tracking maps
            lastKnownCitaIds = currentCitaIds;
            for (Citas cita : allCitas) {
                if (cita.getUpdatedAt() != null) {
                    citaUpdateTimes.put(cita.getId(), cita.getUpdatedAt());
                }
            }

        } catch (Exception e) {
            log.error("Error during database sync of citas", e);
        }
    }

    /**
     * Poll database every 30 seconds to check for user changes from Laravel
     */
    @Scheduled(fixedDelay = 30000, initialDelay = 60000)
    @Transactional(readOnly = true)
    public void syncUsersFromDatabase() {
        try {
            List<User> allUsers = userRepository.findAll();
            Set<Long> currentUserIds = allUsers.stream()
                    .map(User::getId)
                    .collect(Collectors.toSet());

            // Detect new users
            Set<Long> newUserIds = new java.util.HashSet<>(currentUserIds);
            newUserIds.removeAll(lastKnownUserIds);
            
            for (Long userId : newUserIds) {
                User user = allUsers.stream()
                        .filter(u -> u.getId().equals(userId))
                        .findFirst()
                        .orElse(null);
                if (user != null) {
                    log.info("Detected new user from database sync: ID {}", userId);
                    eventPublisher.publishEvent(new UserChangedEvent(this, user, UserChangedEvent.ChangeType.CREATED));
                }
            }

            // Detect updated users
            for (User user : allUsers) {
                LocalDateTime lastKnownUpdate = userUpdateTimes.get(user.getId());
                if (lastKnownUpdate != null && user.getUpdatedAt() != null && 
                    user.getUpdatedAt().isAfter(lastKnownUpdate)) {
                    log.info("Detected updated user from database sync: ID {}", user.getId());
                    eventPublisher.publishEvent(new UserChangedEvent(this, user, UserChangedEvent.ChangeType.UPDATED));
                }
            }

            // Detect deleted users
            Set<Long> deletedUserIds = new java.util.HashSet<>(lastKnownUserIds);
            deletedUserIds.removeAll(currentUserIds);
            
            for (Long userId : deletedUserIds) {
                log.info("Detected deleted user from database sync: ID {}", userId);
                User user = new User();
                user.setId(userId);
                eventPublisher.publishEvent(new UserChangedEvent(this, user, UserChangedEvent.ChangeType.DELETED));
            }

            // Update tracking maps
            lastKnownUserIds = currentUserIds;
            for (User user : allUsers) {
                if (user.getUpdatedAt() != null) {
                    userUpdateTimes.put(user.getId(), user.getUpdatedAt());
                }
            }

        } catch (Exception e) {
            log.error("Error during database sync of users", e);
        }
    }
}
