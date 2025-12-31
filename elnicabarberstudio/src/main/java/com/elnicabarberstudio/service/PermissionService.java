package com.elnicabarberstudio.service;

import com.elnicabarberstudio.model.Permission;
import com.elnicabarberstudio.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for Permission business logic.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PermissionService {

    private final PermissionRepository permissionRepository;

    /**
     * Create a new permission
     */
    public Permission createPermission(Permission permission) {
        log.info("Creating new permission: {}", permission.getName());
        if (permissionRepository.existsByName(permission.getName())) {
            throw new RuntimeException("Permission with name '" + permission.getName() + "' already exists");
        }
        return permissionRepository.save(permission);
    }

    /**
     * Get permission by ID
     */
    @Transactional(readOnly = true)
    public Optional<Permission> getPermissionById(Long id) {
        return permissionRepository.findById(id);
    }

    /**
     * Get permission by name
     */
    @Transactional(readOnly = true)
    public Optional<Permission> getPermissionByName(String name) {
        return permissionRepository.findByName(name);
    }

    /**
     * Get all permissions
     */
    @Transactional(readOnly = true)
    public List<Permission> getAllPermissions() {
        return permissionRepository.findAllByOrderByNameAsc();
    }

    /**
     * Search permissions by name
     */
    @Transactional(readOnly = true)
    public List<Permission> searchPermissions(String searchTerm) {
        return permissionRepository.searchByName(searchTerm);
    }

    /**
     * Get permissions by names
     */
    @Transactional(readOnly = true)
    public List<Permission> getPermissionsByNames(List<String> names) {
        return permissionRepository.findByNameIn(names);
    }

    /**
     * Get permissions by IDs
     */
    @Transactional(readOnly = true)
    public List<Permission> getPermissionsByIds(java.util.Collection<Long> ids) {
        return permissionRepository.findAllById(ids);
    }

    /**
     * Update an existing permission
     */
    public Permission updatePermission(Long id, Permission permissionDetails) {
        log.info("Updating permission with ID: {}", id);
        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Permission not found with id: " + id));

        permission.setName(permissionDetails.getName());
        permission.setGuardName(permissionDetails.getGuardName());

        return permissionRepository.save(permission);
    }

    /**
     * Delete a permission
     */
    public void deletePermission(Long id) {
        log.info("Deleting permission with ID: {}", id);
        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Permission not found with id: " + id));
        
        // Check if permission is assigned to any roles
        if (!permission.getRoles().isEmpty()) {
            throw new RuntimeException("Cannot delete permission that is assigned to roles");
        }
        
        permissionRepository.deleteById(id);
    }

    /**
     * Check if permission exists
     */
    @Transactional(readOnly = true)
    public boolean permissionExists(String name) {
        return permissionRepository.existsByName(name);
    }
}
