package com.elnicabarberstudio.service;

import com.elnicabarberstudio.model.Citas;

/**
 * Interface for sending notifications (email, SMS, WhatsApp)
 */
public interface NotificationService {
    
    /**
     * Send notification when a cita is created
     */
    void notifyCitaCreated(Citas cita);
    
    /**
     * Send notification when a cita is updated
     */
    void notifyCitaUpdated(Citas cita);
    
    /**
     * Send notification when a cita is deleted
     */
    void notifyCitaDeleted(Citas cita);
    
    /**
     * Send reminder notification 30 minutes before cita
     */
    void notifyCitaReminder(Citas cita);
}
