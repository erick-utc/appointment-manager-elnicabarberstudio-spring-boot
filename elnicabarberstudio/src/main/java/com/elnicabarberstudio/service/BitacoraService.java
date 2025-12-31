package com.elnicabarberstudio.service;

import com.elnicabarberstudio.model.BitacoraAccesos;
import com.elnicabarberstudio.model.BitacoraMovimientos;
import com.elnicabarberstudio.model.User;
import com.elnicabarberstudio.repository.BitacoraAccesosRepository;
import com.elnicabarberstudio.repository.BitacoraMovimientosRepository;
import com.elnicabarberstudio.security.SessionManager;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service layer for Bitacora (audit logging) business logic.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class BitacoraService {

    private final BitacoraMovimientosRepository bitacoraMovimientosRepository;
    private final BitacoraAccesosRepository bitacoraAccesosRepository;
    private final SessionManager sessionManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final Logger logger = LoggerFactory.getLogger(BitacoraService.class);

    /**
     * Register an access log (login/logout)
     */
    public void registrarAcceso(User user, String accion) {
        BitacoraAccesos entry = new BitacoraAccesos();
        entry.setUserId(user.getId());
        entry.setAccion(accion);
        entry.setIpAddress("localhost");
        entry.setUserAgent("Desktop App");
        bitacoraAccesosRepository.save(entry);
        logger.info("Access logged: {} - User: {}", accion, user.getEmail());
    }

    /**
     * Register a movement log (CRUD operation)
     */
    public void registrarMovimiento(String accion, String descripcion, String modelo, Long modeloId, Object datosAnteriores, Object datosNuevos) {
        User currentUser = sessionManager.getCurrentUser();
        if (currentUser == null) {
            logger.warn("Cannot log movement: no authenticated user");
            return;
        }

        BitacoraMovimientos entry = new BitacoraMovimientos();
        entry.setUserId(currentUser.getId());
        entry.setAccion(accion);
        entry.setDescripcion(descripcion);
        entry.setModelo(modelo);
        entry.setModeloId(modeloId);
        entry.setIpAddress("localhost");
        entry.setUserAgent("Desktop App");

        try {
            if (datosAnteriores != null) {
                entry.setDatosAnteriores(objectMapper.writeValueAsString(datosAnteriores));
            }
            if (datosNuevos != null) {
                entry.setDatosNuevos(objectMapper.writeValueAsString(datosNuevos));
            }
        } catch (Exception e) {
            logger.error("Error serializing data for bitacora", e);
        }

        bitacoraMovimientosRepository.save(entry);
        logger.info("Movement logged: {} - {} - User: {}", accion, modelo, currentUser.getEmail());
    }

    /**
     * Register a simple movement (without old/new data)
     */
    public void registrarMovimiento(String accion, String descripcion) {
        registrarMovimiento(accion, descripcion, null, null, null, null);
    }

    /**
     * Get access logs by date range
     */
    @Transactional(readOnly = true)
    public List<BitacoraAccesos> getAccesosByDateRange(LocalDateTime start, LocalDateTime end) {
        return bitacoraAccesosRepository.findByDateRange(start, end);
    }

    /**
     * Get movement logs by date range
     */
    @Transactional(readOnly = true)
    public List<BitacoraMovimientos> getMovimientosByDateRange(LocalDateTime start, LocalDateTime end) {
        return bitacoraMovimientosRepository.findByDateRange(start, end);
    }

    /**
     * Get all access logs
     */
    @Transactional(readOnly = true)
    public List<BitacoraAccesos> getAllAccesos() {
        return bitacoraAccesosRepository.findAllByOrderByCreatedAtDesc();
    }

    /**
     * Get all movement logs
     */
    @Transactional(readOnly = true)
    public List<BitacoraMovimientos> getAllMovimientos() {
        return bitacoraMovimientosRepository.findAllByOrderByCreatedAtDesc();
    }

    /**
     * Get access logs by user
     */
    @Transactional(readOnly = true)
    public List<BitacoraAccesos> getAccesosByUser(Long userId) {
        return bitacoraAccesosRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * Get movement logs by user
     */
    @Transactional(readOnly = true)
    public List<BitacoraMovimientos> getMovimientosByUser(Long userId) {
        return bitacoraMovimientosRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * Get movement logs by model
     */
    @Transactional(readOnly = true)
    public List<BitacoraMovimientos> getMovimientosByModelo(String modelo) {
        return bitacoraMovimientosRepository.findByModelo(modelo);
    }

    /**
     * Get movement logs by model and model ID
     */
    @Transactional(readOnly = true)
    public List<BitacoraMovimientos> getMovimientosByModeloAndId(String modelo, Long modeloId) {
        return bitacoraMovimientosRepository.findByModeloAndModeloId(modelo, modeloId);
    }

    /**
     * Get recent access logs
     */
    @Transactional(readOnly = true)
    public List<BitacoraAccesos> getRecentAccesos(int limit) {
        return bitacoraAccesosRepository.findRecentAccesses(limit);
    }

    /**
     * Get recent movement logs
     */
    @Transactional(readOnly = true)
    public List<BitacoraMovimientos> getRecentMovimientos(int limit) {
        return bitacoraMovimientosRepository.findRecentMovements(limit);
    }
}
