package com.elnicabarberstudio.service;

import com.elnicabarberstudio.model.Citas;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Service for scheduling and sending appointment reminders
 * Runs every 5 minutes to check for appointments 30 minutes away
 */
@Service
@Slf4j
public class ReminderSchedulerService {
    
    @Autowired
    private CitasService citasService;
    
    @Autowired
    private EmailNotificationService emailNotificationService;
    
    @Autowired
    private WhatsAppNotificationService whatsAppNotificationService;
    
    /**
     * Check for appointments that need reminders (30 minutes before appointment time)
     * Runs every 5 minutes
     */
    @Scheduled(fixedDelay = 300000, initialDelay = 60000) // 5 minutes, 1 minute initial delay
    public void checkAndSendReminders() {
        try {
            log.debug("Checking for appointments that need reminders...");
            
            LocalDate today = LocalDate.now();
            LocalTime currentTime = LocalTime.now();
            LocalTime reminderTime = currentTime.plusMinutes(30);
            
            // Get today's appointments
            List<Citas> todayCitas = citasService.getCitasByFecha(today);
            
            for (Citas cita : todayCitas) {
                if (cita.getHora() != null) {
                    LocalTime citaTime = cita.getHora();
                    
                    // Check if cita is 30 minutes away (within 1 minute tolerance)
                    if (isWithinReminderWindow(citaTime, reminderTime)) {
                        log.info("Sending reminder for cita ID: {} at {}", cita.getId(), citaTime);
                        
                        try {
                            emailNotificationService.sendCitaReminderEmail(cita);
                        } catch (Exception e) {
                            log.error("Error sending reminder email for cita: {}", cita.getId(), e);
                        }
                        
                        try {
                            whatsAppNotificationService.sendCitaReminderWhatsApp(cita);
                        } catch (Exception e) {
                            log.error("Error sending reminder WhatsApp for cita: {}", cita.getId(), e);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error in reminder scheduler", e);
        }
    }
    
    /**
     * Check if appointment time is within reminder window (30 minutes +/- 1 minute)
     */
    private boolean isWithinReminderWindow(LocalTime citaTime, LocalTime reminderTime) {
        // Check if cita is between 29 and 31 minutes from now
        LocalTime minTime = reminderTime.minusMinutes(1);
        LocalTime maxTime = reminderTime.plusMinutes(1);
        
        return !citaTime.isBefore(minTime) && !citaTime.isAfter(maxTime);
    }
}
