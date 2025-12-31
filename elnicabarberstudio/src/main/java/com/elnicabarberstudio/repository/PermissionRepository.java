package com.elnicabarberstudio.repository;

import com.elnicabarberstudio.model.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Permission entity.
 */
@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {

    // Find permission by name
    Optional<Permission> findByName(String name);

    // Find multiple permissions by names
    List<Permission> findByNameIn(List<String> names);

    // Check if permission exists by name
    boolean existsByName(String name);

    // Find permissions ordered by name
    List<Permission> findAllByOrderByNameAsc();

    // Find permissions by guard name
    List<Permission> findByGuardName(String guardName);

    // Search permissions by name (case-insensitive)
    @Query("SELECT p FROM Permission p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Permission> searchByName(String searchTerm);
}
