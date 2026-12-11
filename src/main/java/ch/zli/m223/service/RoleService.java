package ch.zli.m223.service;

import java.util.List;

import ch.zli.m223.model.Role;
import ch.zli.m223.repository.RoleRepository;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class RoleService {
    @Inject
    RoleRepository roleRepository;

    @Transactional
    void initializeDefaultRole(@Observes StartupEvent event) {
        ensureRoleExists("User");
        ensureRoleExists("Admin");
    }

    @Transactional
    public Role ensureRoleExists(String title) {
        return roleRepository.find("title", title).firstResultOptional().orElseGet(() -> {
            Role role = new Role();
            role.setTitle(title);
            roleRepository.persist(role);
            return role;
        });
    }

    @Transactional
    public Role createRole(Role role) {
        roleRepository.persist(role);
        return role;
    }

    public List<Role> findAll() {
        return roleRepository.listAll();
    }

    @Transactional
    public Role updateRole(Long id, Role role) {

        if (role == null || role.getTitle() == null) {
            throw new NotFoundException("Must contain Role and title");
        }

        Role existingRole = roleRepository.findById(id);

        if (existingRole == null) {
            throw new NotFoundException("Role not found");
        }

        existingRole.setTitle(role.getTitle());
        return existingRole;
    }

    @Transactional
    public void deleteRole(Long id) {
        if (!roleRepository.deleteById(id)) {
            throw new NotFoundException("Role not found");
        }
    }
}
