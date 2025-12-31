package com.elnicabarberstudio.service;

import com.elnicabarberstudio.model.Role;
import com.elnicabarberstudio.model.Permission;
import com.elnicabarberstudio.repository.RoleRepository;
import com.elnicabarberstudio.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Service layer for Role business logic.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final PermissionService permissionService;

    /**
     * Get the permission service
     */
    public PermissionService getPermissionService() {
        return permissionService;
    }

    /**
     * Save a role (create or update)
     */
    public Role saveRole(Role role) {
        if (role.getId() == null) {
            return createRole(role);
        } else {
            return roleRepository.save(role);
        }
    }

    /**
     * Create a new role
     */
    public Role createRole(Role role) {
        log.info("Creating new role: {}", role.getName());
        if (roleRepository.existsByName(role.getName())) {
            throw new RuntimeException("Role with name '" + role.getName() + "' already exists");
        }
        return roleRepository.save(role);
    }

    /**
     * Get role by ID
     */
    @Transactional(readOnly = true)
    public Optional<Role> getRoleById(Long id) {
        return roleRepository.findById(id);
    }

    /**
     * Get role by name
     */
    @Transactional(readOnly = true)
    public Optional<Role> getRoleByName(String name) {
        return roleRepository.findByName(name);
    }

    /**
     * Get all roles
     */
    @Transactional(readOnly = true)
    public List<Role> getAllRoles() {
        return roleRepository.findAllByOrderByNameAsc();
    }

    /**
     * Search roles by name
     */
    @Transactional(readOnly = true)
    public List<Role> searchRoles(String searchTerm) {
        return roleRepository.searchByName(searchTerm);
    }

    /**
     * Update an existing role
     */
    public Role updateRole(Long id, Role roleDetails) {
        log.info("Updating role with ID: {}", id);
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found with id: " + id));

        role.setName(roleDetails.getName());
        role.setGuardName(roleDetails.getGuardName());

        return roleRepository.save(role);
    }

    /**
     * Assign permissions to role
     */
    public Role assignPermissions(Long roleId, Set<Long> permissionIds) {
        log.info("Assigning permissions to role ID: {}", roleId);
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found with id: " + roleId));

        role.getPermissions().clear();
        
        for (Long permissionId : permissionIds) {
            Permission permission = permissionRepository.findById(permissionId)
                    .orElseThrow(() -> new RuntimeException("Permission not found with id: " + permissionId));
            role.addPermission(permission);
        }

        return roleRepository.save(role);
    }

    /**
     * Delete a role
     */
    public void deleteRole(Long id) {
        log.info("Deleting role with ID: {}", id);
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found with id: " + id));
        
        // Check if role is assigned to any users
        if (!role.getUsers().isEmpty()) {
            throw new RuntimeException("Cannot delete role that is assigned to users");
        }
        
        roleRepository.deleteById(id);
    }

    /**
     * Check if role exists
     */
    @Transactional(readOnly = true)
    public boolean roleExists(String name) {
        return roleRepository.existsByName(name);
    }
}
