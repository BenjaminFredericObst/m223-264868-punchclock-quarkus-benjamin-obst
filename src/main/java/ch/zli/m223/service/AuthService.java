package ch.zli.m223.service;

import java.util.ArrayList;
import java.util.List;

import ch.zli.m223.model.ApplicationUser;
import ch.zli.m223.model.Role;
import ch.zli.m223.repository.ApplicationUserRepository;
import ch.zli.m223.repository.RoleRepository;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class AuthService {

    @Inject
    ApplicationUserRepository applicationUserRepository;

    @Inject 
    RoleRepository roleRepository;

    public String login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new BadRequestException("Username and password must not be blank");
        }

        ApplicationUser user = applicationUserRepository.findByUsername(username)
                .orElseThrow(() -> new NotAuthorizedException("Invalid credentials"));

        if (!password.equals(user.getPassword())) {
            throw new NotAuthorizedException("Invalid credentials");
        }

        return Jwt.upn(user.getUsername())
                .issuer("https://example.com/issuer")
                .claim("user_id", user.getId())
                .claim("groups", user.getRoles().stream().map(Role::getTitle).toList())
                .sign();
    }

    @Transactional
    public String register(String username, String password, List<Long> roleIds) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new BadRequestException("Username and password must not be blank");
        }

        if (applicationUserRepository.findByUsername(username).isPresent()) {
            throw new ClientErrorException("Username is already being used", Response.Status.CONFLICT);
        }

        
        ApplicationUser user = new ApplicationUser();
        user.setUsername(username);
        user.setPassword(password);
        user.setRoles(findRoles(roleIds));
        
        applicationUserRepository.persist(user);

        return Jwt.upn(user.getUsername())
                .issuer("https://example.com/issuer")
                .claim("user_id", user.getId())
                .claim("groups", user.getRoles().stream().map(Role::getTitle).toList())
                .sign();
    }

    private List<Role> findRoles(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            Role defaultRole = roleRepository.find("title", "User")
                    .firstResultOptional()
                    .orElseThrow(() -> new IllegalStateException("Default User role is not configured"));

            return List.of(defaultRole);
        }

        List<Role> existingRoles = new ArrayList<>(roleIds.size());

        for (Long roleId : roleIds) {
            if (roleId == null) {
                throw new BadRequestException("roleId must not contain null");
            }

            Role existingRole = roleRepository.findById(roleId);
            if (existingRole == null) {
                throw new NotFoundException("Role not found: " + roleId);
            }
            if ("Admin".equals(existingRole.getTitle())) {
                throw new ForbiddenException("The Admin role cannot be assigned during registration");
            }

            existingRoles.add(existingRole);
        }

        return existingRoles;
    }
}
