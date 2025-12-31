package com.elnicabarberstudio.api;

import com.elnicabarberstudio.event.CitaChangedEvent;
import com.elnicabarberstudio.event.UserChangedEvent;
import com.elnicabarberstudio.model.Citas;
import com.elnicabarberstudio.model.User;
import com.elnicabarberstudio.service.CitasService;
import com.elnicabarberstudio.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST API for receiving sync notifications from Laravel webapp
 * Laravel will call these endpoints when it creates, updates, or deletes citas/users
 */
@RestController
@RequestMapping("/api/sync")
@RequiredArgsConstructor
@Slf4j
public class SyncController {

    private final CitasService citasService;
    private final UserService userService;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Notify Java app that a cita was created in Laravel
     * POST /api/sync/cita/created/{citaId}
     */
    @PostMapping("/cita/created/{citaId}")
    public ResponseEntity<String> onCitaCreatedFromWeb(@PathVariable Long citaId) {
        try {
            log.info("Received notification from Laravel: Cita created with ID {}", citaId);
            
            Citas cita = citasService.getCitaById(citaId)
                    .orElseThrow(() -> new RuntimeException("Cita not found: " + citaId));
            
            // Publish event to refresh dashboard
            eventPublisher.publishEvent(new CitaChangedEvent(this, cita, CitaChangedEvent.ChangeType.CREATED));
            
            return ResponseEntity.ok("Cita created event processed successfully");
        } catch (Exception e) {
            log.error("Error processing cita created notification from Laravel", e);
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    /**
     * Notify Java app that a cita was updated in Laravel
     * POST /api/sync/cita/updated/{citaId}
     */
    @PostMapping("/cita/updated/{citaId}")
    public ResponseEntity<String> onCitaUpdatedFromWeb(@PathVariable Long citaId) {
        try {
            log.info("Received notification from Laravel: Cita updated with ID {}", citaId);
            
            Citas cita = citasService.getCitaById(citaId)
                    .orElseThrow(() -> new RuntimeException("Cita not found: " + citaId));
            
            // Publish event to refresh dashboard
            eventPublisher.publishEvent(new CitaChangedEvent(this, cita, CitaChangedEvent.ChangeType.UPDATED));
            
            return ResponseEntity.ok("Cita updated event processed successfully");
        } catch (Exception e) {
            log.error("Error processing cita updated notification from Laravel", e);
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    /**
     * Notify Java app that a cita was deleted in Laravel
     * POST /api/sync/cita/deleted/{citaId}
     */
    @PostMapping("/cita/deleted/{citaId}")
    public ResponseEntity<String> onCitaDeletedFromWeb(@PathVariable Long citaId) {
        try {
            log.info("Received notification from Laravel: Cita deleted with ID {}", citaId);
            
            // Create a temporary Cita object with just the ID for the event
            Citas cita = new Citas();
            cita.setId(citaId);
            
            // Publish event to refresh dashboard
            eventPublisher.publishEvent(new CitaChangedEvent(this, cita, CitaChangedEvent.ChangeType.DELETED));
            
            return ResponseEntity.ok("Cita deleted event processed successfully");
        } catch (Exception e) {
            log.error("Error processing cita deleted notification from Laravel", e);
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    /**
     * Notify Java app that a user was created in Laravel
     * POST /api/sync/user/created/{userId}
     */
    @PostMapping("/user/created/{userId}")
    public ResponseEntity<String> onUserCreatedFromWeb(@PathVariable Long userId) {
        try {
            log.info("Received notification from Laravel: User created with ID {}", userId);
            
            User user = userService.getUserById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found: " + userId));
            
            // Publish event to refresh dashboard
            eventPublisher.publishEvent(new UserChangedEvent(this, user, UserChangedEvent.ChangeType.CREATED));
            
            return ResponseEntity.ok("User created event processed successfully");
        } catch (Exception e) {
            log.error("Error processing user created notification from Laravel", e);
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    /**
     * Notify Java app that a user was updated in Laravel
     * POST /api/sync/user/updated/{userId}
     */
    @PostMapping("/user/updated/{userId}")
    public ResponseEntity<String> onUserUpdatedFromWeb(@PathVariable Long userId) {
        try {
            log.info("Received notification from Laravel: User updated with ID {}", userId);
            
            User user = userService.getUserById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found: " + userId));
            
            // Publish event to refresh dashboard
            eventPublisher.publishEvent(new UserChangedEvent(this, user, UserChangedEvent.ChangeType.UPDATED));
            
            return ResponseEntity.ok("User updated event processed successfully");
        } catch (Exception e) {
            log.error("Error processing user updated notification from Laravel", e);
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    /**
     * Notify Java app that a user was deleted in Laravel
     * POST /api/sync/user/deleted/{userId}
     */
    @PostMapping("/user/deleted/{userId}")
    public ResponseEntity<String> onUserDeletedFromWeb(@PathVariable Long userId) {
        try {
            log.info("Received notification from Laravel: User deleted with ID {}", userId);
            
            // Create a temporary User object with just the ID for the event
            User user = new User();
            user.setId(userId);
            
            // Publish event to refresh dashboard
            eventPublisher.publishEvent(new UserChangedEvent(this, user, UserChangedEvent.ChangeType.DELETED));
            
            return ResponseEntity.ok("User deleted event processed successfully");
        } catch (Exception e) {
            log.error("Error processing user deleted notification from Laravel", e);
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    /**
     * Health check endpoint for sync API
     * GET /api/sync/health
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Sync API is healthy and ready to receive notifications from Laravel");
    }
}
