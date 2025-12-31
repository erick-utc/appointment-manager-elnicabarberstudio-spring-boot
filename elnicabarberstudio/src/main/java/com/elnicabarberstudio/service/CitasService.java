package com.elnicabarberstudio.service;

import com.elnicabarberstudio.model.Citas;
import com.elnicabarberstudio.repository.CitasRepository;
import com.elnicabarberstudio.repository.UserRepository;
import com.elnicabarberstudio.repository.PaquetesRepository;
import com.elnicabarberstudio.event.CitaChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for Citas (Appointments) business logic.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CitasService {

    private final CitasRepository citasRepository;
    private final UserRepository userRepository;
    private final PaquetesRepository paquetesRepository;
    private final EmailNotificationService emailNotificationService;
    private final WhatsAppNotificationService whatsAppNotificationService;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Create a new appointment
     */
    public Citas createCita(Citas cita) {
        log.info("Creating new appointment for client ID: {} with barber ID: {}", 
                 cita.getClienteId(), cita.getBarberoId());
        
        // Check if time slot is available
        if (isTimeSlotAvailable(cita.getBarberoId(), cita.getFecha(), cita.getHora())) {
            Citas savedCita = citasRepository.save(cita);
            
            // Reload cita and manually load relationships
            Citas fullCita = citasRepository.findById(savedCita.getId())
                    .orElseThrow(() -> new RuntimeException("Could not reload saved cita"));
            
            // Manually load relationships since @JoinColumn has insertable=false, updatable=false
            loadCitaRelationships(fullCita);
            
            // Log for debugging
            log.info("Loaded cita - Cliente: {}, Barbero: {}, Paquete: {}",
                    fullCita.getCliente() != null,
                    fullCita.getBarbero() != null,
                    fullCita.getPaquete() != null);
            if (fullCita.getCliente() != null) {
                log.info("Cliente name: {}", fullCita.getCliente().getNombre());
            }
            
            // Send notifications
            try {
                if (fullCita.getCliente() != null && fullCita.getBarbero() != null) {
                    emailNotificationService.sendCitaCreatedEmail(fullCita);
                    log.info("Email notification sent for new cita");
                    
                    // Send WhatsApp but don't fail if it errors (Twilio may not be configured)
                    try {
                        whatsAppNotificationService.sendCitaCreatedWhatsApp(fullCita);
                        log.info("WhatsApp notification sent for new cita");
                    } catch (Exception whatsappError) {
                        log.warn("WhatsApp notification failed (this is non-critical): {}", whatsappError.getMessage());
                    }
                } else {
                    log.warn("Cannot send notifications - cliente or barbero is null");
                }
            } catch (Exception e) {
                log.error("Error sending notifications for new cita", e);
            }
            
            // Publish event for observers (e.g., dashboard refresh)
            eventPublisher.publishEvent(new CitaChangedEvent(this, fullCita, CitaChangedEvent.ChangeType.CREATED));
            
            return fullCita;
        } else {
            throw new RuntimeException("Time slot is not available for this barber");
        }
    }

    /**
     * Get appointment by ID
     */
    @Transactional(readOnly = true)
    public Optional<Citas> getCitaById(Long id) {
        return citasRepository.findById(id);
    }

    /**
     * Get all appointments
     */
    @Transactional(readOnly = true)
    public List<Citas> getAllCitas() {
        return citasRepository.findAll();
    }

    /**
     * Get appointments by client
     */
    @Transactional(readOnly = true)
    public List<Citas> getCitasByClienteId(Long clienteId) {
        return citasRepository.findByClienteId(clienteId);
    }

    /**
     * Get appointments by barber
     */
    @Transactional(readOnly = true)
    public List<Citas> getCitasByBarberoId(Long barberoId) {
        return citasRepository.findByBarberoId(barberoId);
    }

    /**
     * Get appointments by package
     */
    @Transactional(readOnly = true)
    public List<Citas> getCitasByPaqueteId(Long paqueteId) {
        return citasRepository.findByPaqueteId(paqueteId);
    }

    /**
     * Get appointments by date
     */
    @Transactional(readOnly = true)
    public List<Citas> getCitasByFecha(LocalDate fecha) {
        return citasRepository.findByFecha(fecha);
    }

    /**
     * Get appointments by date range
     */
    @Transactional(readOnly = true)
    public List<Citas> getCitasByFechaRange(LocalDate startDate, LocalDate endDate) {
        return citasRepository.findByFechaBetween(startDate, endDate);
    }

    /**
     * Get appointments by barber and date
     */
    @Transactional(readOnly = true)
    public List<Citas> getCitasByBarberoAndFecha(Long barberoId, LocalDate fecha) {
        return citasRepository.findByBarberoIdAndFecha(barberoId, fecha);
    }

    /**
     * Get appointments by client and date range
     */
    @Transactional(readOnly = true)
    public List<Citas> getCitasByClienteAndFechaRange(Long clienteId, LocalDate startDate, LocalDate endDate) {
        return citasRepository.findByClienteIdAndFechaBetween(clienteId, startDate, endDate);
    }

    /**
     * Get appointments by barber and date range
     */
    @Transactional(readOnly = true)
    public List<Citas> getCitasByBarberoAndFechaRange(Long barberoId, LocalDate startDate, LocalDate endDate) {
        return citasRepository.findByBarberoIdAndFechaBetween(barberoId, startDate, endDate);
    }

    /**
     * Get today's appointments
     */
    @Transactional(readOnly = true)
    public List<Citas> getTodaysCitas() {
        return citasRepository.findTodaysAppointments();
    }

    /**
     * Get today's appointments for a specific barber
     */
    @Transactional(readOnly = true)
    public List<Citas> getTodaysCitasByBarbero(Long barberoId) {
        return citasRepository.findTodaysAppointmentsByBarbero(barberoId);
    }

    /**
     * Get upcoming appointments
     */
    @Transactional(readOnly = true)
    public List<Citas> getUpcomingCitas() {
        return citasRepository.findUpcomingAppointments();
    }

    /**
     * Get past appointments
     */
    @Transactional(readOnly = true)
    public List<Citas> getPastCitas() {
        return citasRepository.findPastAppointments();
    }

    /**
     * Get appointments by day of week
     */
    @Transactional(readOnly = true)
    public List<Citas> getCitasByDia(String dia) {
        return citasRepository.findByDia(dia);
    }

    /**
     * Check if time slot is available
     */
    @Transactional(readOnly = true)
    public boolean isTimeSlotAvailable(Long barberoId, LocalDate fecha, LocalTime hora) {
        return !citasRepository.existsByBarberoIdAndFechaAndHora(barberoId, fecha, hora);
    }

    /**
     * Count appointments by barber
     */
    @Transactional(readOnly = true)
    public long countCitasByBarbero(Long barberoId) {
        return citasRepository.countByBarberoId(barberoId);
    }

    /**
     * Count appointments by client
     */
    @Transactional(readOnly = true)
    public long countCitasByCliente(Long clienteId) {
        return citasRepository.countByClienteId(clienteId);
    }

    /**
     * Update an existing appointment
     */
    public Citas updateCita(Long id, Citas citaDetails) {
        log.info("Updating appointment with ID: {}", id);
        Citas cita = citasRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found with id: " + id));

        // If changing barber, date, or time, check availability
        if (!cita.getBarberoId().equals(citaDetails.getBarberoId()) ||
            !cita.getFecha().equals(citaDetails.getFecha()) ||
            !cita.getHora().equals(citaDetails.getHora())) {
            
            if (!isTimeSlotAvailable(citaDetails.getBarberoId(), citaDetails.getFecha(), citaDetails.getHora())) {
                throw new RuntimeException("Time slot is not available for this barber");
            }
        }

        cita.setClienteId(citaDetails.getClienteId());
        cita.setBarberoId(citaDetails.getBarberoId());
        cita.setPaqueteId(citaDetails.getPaqueteId());
        cita.setDia(citaDetails.getDia());
        cita.setFecha(citaDetails.getFecha());
        cita.setHora(citaDetails.getHora());

        Citas updatedCita = citasRepository.save(cita);
        
        // Reload cita and manually load relationships
        Citas fullCita = citasRepository.findById(updatedCita.getId())
                .orElseThrow(() -> new RuntimeException("Could not reload updated cita"));
        
        // Manually load relationships since @JoinColumn has insertable=false, updatable=false
        loadCitaRelationships(fullCita);
        
        // Send notifications
        try {
            if (fullCita.getCliente() != null && fullCita.getBarbero() != null) {
                emailNotificationService.sendCitaUpdatedEmail(fullCita);
                log.info("Email notification sent for updated cita");
                
                // Send WhatsApp but don't fail if it errors (Twilio may not be configured)
                try {
                    whatsAppNotificationService.sendCitaUpdatedWhatsApp(fullCita);
                    log.info("WhatsApp notification sent for updated cita");
                } catch (Exception whatsappError) {
                    log.warn("WhatsApp notification failed (this is non-critical): {}", whatsappError.getMessage());
                }
            } else {
                log.warn("Cannot send notifications - cliente or barbero is null");
            }
        } catch (Exception e) {
            log.error("Error sending notifications for updated cita", e);
        }
        
        // Publish event for observers (e.g., dashboard refresh)
        eventPublisher.publishEvent(new CitaChangedEvent(this, fullCita, CitaChangedEvent.ChangeType.UPDATED));
        
        return fullCita;
    }

    /**
     * Delete an appointment
     */
    public void deleteCita(Long id) {
        log.info("Deleting appointment with ID: {}", id);
        
        // Get cita before deleting
        Citas cita = citasRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found with id: " + id));
        
        // Manually load relationships since @JoinColumn has insertable=false, updatable=false
        loadCitaRelationships(cita);
        
        // Send notifications
        try {
            if (cita.getCliente() != null && cita.getBarbero() != null) {
                emailNotificationService.sendCitaDeletedEmail(cita);
                log.info("Email notification sent for deleted cita");
                
                // Send WhatsApp but don't fail if it errors (Twilio may not be configured)
                try {
                    whatsAppNotificationService.sendCitaDeletedWhatsApp(cita);
                    log.info("WhatsApp notification sent for deleted cita");
                } catch (Exception whatsappError) {
                    log.warn("WhatsApp notification failed (this is non-critical): {}", whatsappError.getMessage());
                }
            } else {
                log.warn("Cannot send notifications - cliente or barbero is null");
            }
        } catch (Exception e) {
            log.error("Error sending notifications for deleted cita", e);
        }
        
        // Publish event for observers (e.g., dashboard refresh)
        eventPublisher.publishEvent(new CitaChangedEvent(this, cita, CitaChangedEvent.ChangeType.DELETED));
        
        citasRepository.deleteById(id);
    }

    /**
     * Delete all appointments for a client
     */
    public void deleteCitasByCliente(Long clienteId) {
        log.info("Deleting all appointments for client ID: {}", clienteId);
        citasRepository.deleteByClienteId(clienteId);
    }

    /**
     * Delete all appointments for a barber
     */
    public void deleteCitasByBarbero(Long barberoId) {
        log.info("Deleting all appointments for barber ID: {}", barberoId);
        citasRepository.deleteByBarberoId(barberoId);
    }

    /**
     * Helper method to manually load relationships for a Cita
     * This is needed because @JoinColumn has insertable=false, updatable=false
     */
    private void loadCitaRelationships(Citas cita) {
        if (cita.getClienteId() != null) {
            cita.setCliente(userRepository.findById(cita.getClienteId()).orElse(null));
        }
        if (cita.getBarberoId() != null) {
            cita.setBarbero(userRepository.findById(cita.getBarberoId()).orElse(null));
        }
        if (cita.getPaqueteId() != null) {
            cita.setPaquete(paquetesRepository.findById(cita.getPaqueteId()).orElse(null));
        }
    }
}
