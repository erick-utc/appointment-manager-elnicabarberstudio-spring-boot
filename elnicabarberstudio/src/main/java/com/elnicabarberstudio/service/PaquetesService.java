package com.elnicabarberstudio.service;

import com.elnicabarberstudio.model.Paquetes;
import com.elnicabarberstudio.repository.PaquetesRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for Paquetes business logic.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PaquetesService {

    private final PaquetesRepository paquetesRepository;

    /**
     * Create a new package
     */
    public Paquetes createPaquete(Paquetes paquete) {
        log.info("Creating new package: {}", paquete.getNombre());
        return paquetesRepository.save(paquete);
    }

    /**
     * Get package by ID
     */
    @Transactional(readOnly = true)
    public Optional<Paquetes> getPaqueteById(Long id) {
        return paquetesRepository.findById(id);
    }

    /**
     * Get all packages
     */
    @Transactional(readOnly = true)
    public List<Paquetes> getAllPaquetes() {
        return paquetesRepository.findAll();
    }

    /**
     * Get all active packages
     */
    @Transactional(readOnly = true)
    public List<Paquetes> getAllActivePaquetes() {
        return paquetesRepository.findAllActive();
    }

    /**
     * Get all inactive packages
     */
    @Transactional(readOnly = true)
    public List<Paquetes> getAllInactivePaquetes() {
        return paquetesRepository.findAllInactive();
    }

    /**
     * Search packages by name
     */
    @Transactional(readOnly = true)
    public List<Paquetes> searchPaquetesByName(String nombre) {
        return paquetesRepository.findByNombreContainingIgnoreCase(nombre);
    }

    /**
     * Get packages within price range
     */
    @Transactional(readOnly = true)
    public List<Paquetes> getPaquetesByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return paquetesRepository.findByPrecioBetween(minPrice, maxPrice);
    }

    /**
     * Get packages cheaper than max price
     */
    @Transactional(readOnly = true)
    public List<Paquetes> getPaquetesCheaperThan(BigDecimal maxPrice) {
        return paquetesRepository.findByPrecioLessThanEqual(maxPrice);
    }

    /**
     * Get packages more expensive than min price
     */
    @Transactional(readOnly = true)
    public List<Paquetes> getPaquetesMoreExpensiveThan(BigDecimal minPrice) {
        return paquetesRepository.findByPrecioGreaterThanEqual(minPrice);
    }

    /**
     * Get active packages ordered by price ascending
     */
    @Transactional(readOnly = true)
    public List<Paquetes> getActivePaquetesOrderByPriceAsc() {
        return paquetesRepository.findAllActiveOrderByPrecioAsc();
    }

    /**
     * Get active packages ordered by price descending
     */
    @Transactional(readOnly = true)
    public List<Paquetes> getActivePaquetesOrderByPriceDesc() {
        return paquetesRepository.findAllActiveOrderByPrecioDesc();
    }

    /**
     * Update an existing package
     */
    public Paquetes updatePaquete(Long id, Paquetes paqueteDetails) {
        log.info("Updating package with ID: {}", id);
        Paquetes paquete = paquetesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Package not found with id: " + id));

        paquete.setNombre(paqueteDetails.getNombre());
        paquete.setPrecio(paqueteDetails.getPrecio());
        paquete.setDescripcion(paqueteDetails.getDescripcion());
        paquete.setDesactivado(paqueteDetails.getDesactivado());

        return paquetesRepository.save(paquete);
    }

    /**
     * Activate a package
     */
    public Paquetes activatePaquete(Long id) {
        log.info("Activating package with ID: {}", id);
        Paquetes paquete = paquetesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Package not found with id: " + id));
        paquete.setDesactivado(false);
        return paquetesRepository.save(paquete);
    }

    /**
     * Deactivate a package
     */
    public Paquetes deactivatePaquete(Long id) {
        log.info("Deactivating package with ID: {}", id);
        Paquetes paquete = paquetesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Package not found with id: " + id));
        paquete.setDesactivado(true);
        return paquetesRepository.save(paquete);
    }

    /**
     * Delete a package
     */
    public void deletePaquete(Long id) {
        log.info("Deleting package with ID: {}", id);
        paquetesRepository.deleteById(id);
    }
}
