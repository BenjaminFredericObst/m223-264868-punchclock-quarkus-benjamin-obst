package ch.zli.m223.controller;

import java.util.List;

import org.eclipse.microprofile.openapi.annotations.Operation;

import ch.zli.m223.dto.RoleDto;
import ch.zli.m223.model.Role;
import ch.zli.m223.service.RoleService;
import io.smallrye.common.constraint.NotNull;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/roles")
@RolesAllowed("Admin")
@org.eclipse.microprofile.openapi.annotations.tags.Tag(name = "Roles", description = "Handling of roles")
public class RoleController {

    @Inject
    RoleService roleService;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Index all Roles", description = "Return a list of all Roles")
    public List<RoleDto> index() {
        return roleService.findAll().stream().map(RoleController::toDto).toList();
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Creates a new Role", description = "Creates a new Role and returns it")
    public RoleDto create(@NotNull RoleDto role) {
        return toDto(roleService.createRole(toRole(role)));
    }

    @PUT
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Updates an role", description = "Replaces an title of an exisitng role")
    public RoleDto update(@PathParam("id") Long id, @NotNull RoleDto role) {
        return toDto(roleService.updateRole(id, toRole(role)));
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Deletes an role", description = "Deletes an existing role by its ID")
    public Response delete(@PathParam("id") Long id) {
        roleService.deleteRole(id);
        return Response.noContent().build();

    }

    private static Role toRole(RoleDto dto) {
        if (dto == null) {
            return null;
        }

        Role role = new Role();
        role.setTitle(dto.getTitle());
        return role;
    }

    private static RoleDto toDto(Role role) {
        if (role == null) {
            return null;
        }

        RoleDto dto = new RoleDto();
        dto.setId(role.getId());
        dto.setTitle(role.getTitle());
        return dto;

    }
}