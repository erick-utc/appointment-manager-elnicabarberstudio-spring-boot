package com.elnicabarberstudio.service;

import com.elnicabarberstudio.model.Citas;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

/**
 * WhatsApp/SMS notification service using Twilio
 * 
 * To enable this service:
 * 1. Add to pom.xml: com.twilio.sdk:twilio:latest
 * 2. Set environment variables:
 *    - TWILIO_ACCOUNT_SID
 *    - TWILIO_AUTH_TOKEN
 *    - TWILIO_WHATSAPP_FROM (e.g., whatsapp:+50664412116)
 * 
 * Or add to application.properties:
 *    twilio.account-sid=your_sid
 *    twilio.auth-token=your_token
 *    twilio.whatsapp-from=whatsapp:+50664412116
 */
@Service
@Slf4j
public class WhatsAppNotificationService {
    
    @Value("${twilio.account-sid:}")
    private String accountSid;
    
    @Value("${twilio.auth-token:}")
    private String authToken;
    
    @Value("${twilio.whatsapp-from:+17654357920}")
    private String whatsappFromNumber;
    
    @PostConstruct
    public void init() {
        log.info("WhatsAppNotificationService initialized");
        log.info("Twilio configured: {}", isTwilioConfigured());
        if (accountSid != null && !accountSid.isEmpty()) {
            log.info("Twilio Account SID (first 5 chars): {}...", accountSid.substring(0, Math.min(5, accountSid.length())));
        }
        log.info("WhatsApp From Number: {}", whatsappFromNumber);
    }
    
    private boolean isTwilioConfigured() {
        return accountSid != null && !accountSid.isEmpty() && 
               authToken != null && !authToken.isEmpty();
    }
    
    public void sendCitaCreatedWhatsApp(Citas cita) {
        if (!isTwilioConfigured()) {
            log.warn("Twilio not configured. WhatsApp notifications disabled.");
            return;
        }
        
        // Check if required relationships are loaded
        if (cita.getCliente() == null || cita.getBarbero() == null || cita.getPaquete() == null) {
            log.warn("Cannot send WhatsApp - missing relationships. Cliente: {}, Barbero: {}, Paquete: {}",
                    cita.getCliente() != null, cita.getBarbero() != null, cita.getPaquete() != null);
            return;
        }
        
        try {
            // Send to client
            String clientTelefono = cita.getCliente().getTelefono();
            if (clientTelefono != null && !clientTelefono.isEmpty()) {
                String message = String.format(
                    "¡Hola %s! 👋\n\n" +
                    "Su cita ha sido confirmada ✅\n\n" +
                    "📅 Fecha: %s\n" +
                    "🕐 Hora: %s\n" +
                    "💈 Barbero: %s\n" +
                    "💇 Servicio: %s\n" +
                    "💰 Precio: ₡%s\n\n" +
                    "¡Gracias por elegirnos! 🙏\n" +
                    "El Nica Barber Studio",
                    cita.getCliente().getNombre(),
                    cita.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    cita.getHora().format(DateTimeFormatter.ofPattern("HH:mm")),
                    cita.getBarbero().getNombre(),
                    cita.getPaquete().getNombre(),
                    cita.getPaquete().getPrecio()
                );
                
                sendWhatsApp(clientTelefono, message);
                log.info("Cita created WhatsApp sent to client: {}", clientTelefono);
            } else {
                log.warn("No phone found for client: {}", cita.getCliente().getId());
            }
            
            // Send to barber
            String barberoTelefono = cita.getBarbero().getTelefono();
            if (barberoTelefono != null && !barberoTelefono.isEmpty()) {
                String message = String.format(
                    "¡Hola %s! 👋\n\n" +
                    "Se ha agendado una nueva cita para usted ✅\n\n" +
                    "👤 Cliente: %s\n" +
                    "📅 Fecha: %s\n" +
                    "🕐 Hora: %s\n" +
                    "💇 Servicio: %s\n" +
                    "💰 Precio: ₡%s\n\n" +
                    "El Nica Barber Studio",
                    cita.getBarbero().getNombre(),
                    cita.getCliente().getNombre(),
                    cita.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    cita.getHora().format(DateTimeFormatter.ofPattern("HH:mm")),
                    cita.getPaquete().getNombre(),
                    cita.getPaquete().getPrecio()
                );
                
                sendWhatsApp(barberoTelefono, message);
                log.info("Cita created WhatsApp sent to barber: {}", barberoTelefono);
            } else {
                log.warn("No phone found for barber: {}", cita.getBarbero().getId());
            }
        } catch (Exception e) {
            log.error("Error sending cita created WhatsApp", e);
        }
    }
    
    public void sendCitaUpdatedWhatsApp(Citas cita) {
        if (!isTwilioConfigured()) {
            log.warn("Twilio not configured. WhatsApp notifications disabled.");
            return;
        }
        
        try {
            // Send to client
            String clientTelefono = cita.getCliente().getTelefono();
            if (clientTelefono != null && !clientTelefono.isEmpty()) {
                String message = String.format(
                    "¡Hola %s! 📋\n\n" +
                    "Su cita ha sido actualizada ✏️\n\n" +
                    "📅 Fecha: %s\n" +
                    "🕐 Hora: %s\n" +
                    "💈 Barbero: %s\n" +
                    "💇 Servicio: %s\n" +
                    "💰 Precio: ₡%s\n\n" +
                    "Por favor confirme que estos datos sean correctos.\n\n" +
                    "El Nica Barber Studio",
                    cita.getCliente().getNombre(),
                    cita.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    cita.getHora().format(DateTimeFormatter.ofPattern("HH:mm")),
                    cita.getBarbero().getNombre(),
                    cita.getPaquete().getNombre(),
                    cita.getPaquete().getPrecio()
                );
                
                sendWhatsApp(clientTelefono, message);
                log.info("Cita updated WhatsApp sent to client: {}", clientTelefono);
            } else {
                log.warn("No phone found for client: {}", cita.getCliente().getId());
            }
            
            // Send to barber
            String barberoTelefono = cita.getBarbero().getTelefono();
            if (barberoTelefono != null && !barberoTelefono.isEmpty()) {
                String message = String.format(
                    "¡Hola %s! 📋\n\n" +
                    "La cita de %s ha sido actualizada ✏️\n\n" +
                    "👤 Cliente: %s\n" +
                    "📅 Fecha: %s\n" +
                    "🕐 Hora: %s\n" +
                    "💇 Servicio: %s\n" +
                    "💰 Precio: ₡%s\n\n" +
                    "El Nica Barber Studio",
                    cita.getBarbero().getNombre(),
                    cita.getCliente().getNombre(),
                    cita.getCliente().getNombre(),
                    cita.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    cita.getHora().format(DateTimeFormatter.ofPattern("HH:mm")),
                    cita.getPaquete().getNombre(),
                    cita.getPaquete().getPrecio()
                );
                
                sendWhatsApp(barberoTelefono, message);
                log.info("Cita updated WhatsApp sent to barber: {}", barberoTelefono);
            } else {
                log.warn("No phone found for barber: {}", cita.getBarbero().getId());
            }
        } catch (Exception e) {
            log.error("Error sending cita updated WhatsApp", e);
        }
    }
    
    public void sendCitaDeletedWhatsApp(Citas cita) {
        if (!isTwilioConfigured()) {
            log.warn("Twilio not configured. WhatsApp notifications disabled.");
            return;
        }
        
        try {
            // Send to client
            String clientTelefono = cita.getCliente().getTelefono();
            if (clientTelefono != null && !clientTelefono.isEmpty()) {
                String message = String.format(
                    "¡Hola %s! 📞\n\n" +
                    "Su cita ha sido cancelada ❌\n\n" +
                    "📅 Fecha: %s\n" +
                    "🕐 Hora: %s\n" +
                    "💈 Barbero: %s\n\n" +
                    "Si desea agendar una nueva cita, por favor contáctenos.\n\n" +
                    "El Nica Barber Studio",
                    cita.getCliente().getNombre(),
                    cita.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    cita.getHora().format(DateTimeFormatter.ofPattern("HH:mm")),
                    cita.getBarbero().getNombre()
                );
                
                sendWhatsApp(clientTelefono, message);
                log.info("Cita deleted WhatsApp sent to client: {}", clientTelefono);
            } else {
                log.warn("No phone found for client: {}", cita.getCliente().getId());
            }
            
            // Send to barber
            String barberoTelefono = cita.getBarbero().getTelefono();
            if (barberoTelefono != null && !barberoTelefono.isEmpty()) {
                String message = String.format(
                    "¡Hola %s! ❌\n\n" +
                    "Se ha cancelado la siguiente cita:\n\n" +
                    "👤 Cliente: %s\n" +
                    "📅 Fecha: %s\n" +
                    "🕐 Hora: %s\n" +
                    "💇 Paquete: %s\n\n" +
                    "El Nica Barber Studio",
                    cita.getBarbero().getNombre(),
                    cita.getCliente().getNombre(),
                    cita.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    cita.getHora().format(DateTimeFormatter.ofPattern("HH:mm")),
                    cita.getPaquete().getNombre()
                );
                
                sendWhatsApp(barberoTelefono, message);
                log.info("Cita deleted WhatsApp sent to barber: {}", barberoTelefono);
            } else {
                log.warn("No phone found for barber: {}", cita.getBarbero().getId());
            }
        } catch (Exception e) {
            log.error("Error sending cita deleted WhatsApp", e);
        }
    }
    
    public void sendCitaReminderWhatsApp(Citas cita) {
        if (!isTwilioConfigured()) {
            log.warn("Twilio not configured. WhatsApp notifications disabled.");
            return;
        }
        
        try {
            String telefono = cita.getCliente().getTelefono();
            if (telefono == null || telefono.isEmpty()) {
                log.warn("No phone found for client: {}", cita.getCliente().getId());
                return;
            }
            
            String message = String.format(
                "¡Recordatorio! ⏰\n\n" +
                "Tiene una cita en 30 minutos ⏱️\n\n" +
                "🕐 Hora: %s\n" +
                "💈 Barbero: %s\n" +
                "💇 Servicio: %s\n\n" +
                "¡No olvide llegar a tiempo! 🏃\n\n" +
                "El Nica Barber Studio",
                cita.getHora().format(DateTimeFormatter.ofPattern("HH:mm")),
                cita.getBarbero().getNombre(),
                cita.getPaquete().getNombre()
            );
            
            sendWhatsApp(telefono, message);
            log.info("Cita reminder WhatsApp sent to: {}", telefono);
        } catch (Exception e) {
            log.error("Error sending cita reminder WhatsApp", e);
        }
    }
    
    private void sendWhatsApp(String toPhoneNumber, String message) {
        if (!isTwilioConfigured()) {
            log.warn("Twilio not configured. Cannot send WhatsApp message.");
            return;
        }
        
        try {
            // Initialize Twilio
            Twilio.init(accountSid, authToken);
            
            // Format phone number for Twilio (add country code if needed)
            String formattedPhone = formatPhoneNumber(toPhoneNumber);
            
            // Construct WhatsApp URIs (format: whatsapp:+1234567890)
            String whatsappFrom = "whatsapp:" + whatsappFromNumber;
            String whatsappTo = "whatsapp:" + formattedPhone;
            
            log.debug("Sending WhatsApp from: {} to: {}", whatsappFrom, whatsappTo);
            
            // Send WhatsApp message
            Message msg = Message.creator(
                    new PhoneNumber(whatsappTo),      // To number
                    new PhoneNumber(whatsappFrom),    // From number
                    message                           // Message body
                )
                .create();
            
            log.info("WhatsApp message sent successfully. SID: {}", msg.getSid());
        } catch (Exception e) {
            log.error("Error sending WhatsApp message to {}: {}", toPhoneNumber, e.getMessage());
            log.debug("Full error details:", e);
        }
    }
    
    /**
     * Format phone number for Twilio (ensure it has country code)
     */
    private String formatPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return "";
        }
        
        // Remove any non-digit characters except leading +
        String cleaned = phoneNumber.replaceAll("[^0-9+]", "");
        
        // If already has +, return as is
        if (cleaned.startsWith("+")) {
            return cleaned;
        }
        
        // Remove any non-digit characters
        cleaned = cleaned.replaceAll("[^0-9]", "");
        
        // If no country code (Costa Rica is +506), add it
        if (cleaned.length() == 8) {
            // Costa Rica local format (8 digits)
            cleaned = "+506" + cleaned;
        } else if (cleaned.length() == 10 && cleaned.startsWith("0")) {
            // Costa Rica with leading 0
            cleaned = "+506" + cleaned.substring(1);
        } else if (!cleaned.startsWith("+") && cleaned.length() >= 10) {
            // Assume US/international format without +
            cleaned = "+" + cleaned;
        }
        
        log.debug("Formatted phone number from {} to {}", phoneNumber, cleaned);
        return cleaned;
    }
}
