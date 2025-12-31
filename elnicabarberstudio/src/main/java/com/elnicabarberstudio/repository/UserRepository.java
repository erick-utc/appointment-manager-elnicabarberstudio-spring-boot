package com.elnicabarberstudio.repository;

import com.elnicabarberstudio.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Find user by email
    Optional<User> findByEmail(String email);

    // Find user by correo (alternative email field)
    Optional<User> findByCorreo(String correo);

    // Find all enabled users (not disabled)
    @Query("SELECT u FROM User u WHERE u.desabilitado = false OR u.desabilitado IS NULL")
    List<User> findAllEnabled();

    // Find all disabled users
    @Query("SELECT u FROM User u WHERE u.desabilitado = true")
    List<User> findAllDisabled();

    // Find users by name (searching in nombre, primerApellido, segundoApellido)
    @Query("SELECT u FROM User u WHERE LOWER(u.nombre) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(u.primerApellido) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(u.segundoApellido) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<User> searchByName(@Param("searchTerm") String searchTerm);

    // Find users by phone
    List<User> findByTelefonoContaining(String telefono);

    // Check if email exists
    boolean existsByEmail(String email);

    // Find barbers (users who have appointments as barbero)
    @Query("SELECT DISTINCT u FROM User u JOIN u.citasComoBarbero c WHERE (u.desabilitado = false OR u.desabilitado IS NULL)")
    List<User> findAllBarbers();

    // Find clients (users who have appointments as cliente)
    @Query("SELECT DISTINCT u FROM User u JOIN u.citasComoCliente c WHERE (u.desabilitado = false OR u.desabilitado IS NULL)")
    List<User> findAllClients();
}
