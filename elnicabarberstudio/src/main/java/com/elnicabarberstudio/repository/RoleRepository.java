package com.elnicabarberstudio.repository;

import com.elnicabarberstudio.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Role entity.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    // Find role by name
    Optional<Role> findByName(String name);

    // Check if role exists by name
    boolean existsByName(String name);

    // Find roles ordered by name
    List<Role> findAllByOrderByNameAsc();

    // Find roles by guard name
    List<Role> findByGuardName(String guardName);

    // Search roles by name (case-insensitive)
    @Query("SELECT r FROM Role r WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Role> searchByName(String searchTerm);
}
