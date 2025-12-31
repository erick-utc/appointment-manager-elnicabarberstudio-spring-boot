package com.elnicabarberstudio.repository;

import com.elnicabarberstudio.model.Paquetes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Repository interface for Paquetes entity.
 */
@Repository
public interface PaquetesRepository extends JpaRepository<Paquetes, Long> {

    // Find all active packages
    @Query("SELECT p FROM Paquetes p WHERE p.desactivado = false OR p.desactivado IS NULL")
    List<Paquetes> findAllActive();

    // Find all inactive packages
    @Query("SELECT p FROM Paquetes p WHERE p.desactivado = true")
    List<Paquetes> findAllInactive();

    // Find packages by name (case-insensitive)
    List<Paquetes> findByNombreContainingIgnoreCase(String nombre);

    // Find packages within price range
    List<Paquetes> findByPrecioBetween(BigDecimal minPrice, BigDecimal maxPrice);

    // Find packages cheaper than specific price
    List<Paquetes> findByPrecioLessThanEqual(BigDecimal maxPrice);

    // Find packages more expensive than specific price
    List<Paquetes> findByPrecioGreaterThanEqual(BigDecimal minPrice);

    // Order packages by price ascending
    @Query("SELECT p FROM Paquetes p WHERE p.desactivado = false OR p.desactivado IS NULL ORDER BY p.precio ASC")
    List<Paquetes> findAllActiveOrderByPrecioAsc();

    // Order packages by price descending
    @Query("SELECT p FROM Paquetes p WHERE p.desactivado = false OR p.desactivado IS NULL ORDER BY p.precio DESC")
    List<Paquetes> findAllActiveOrderByPrecioDesc();
}
