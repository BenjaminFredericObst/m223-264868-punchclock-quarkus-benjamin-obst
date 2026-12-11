package ch.zli.m223.controller;

import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import ch.zli.m223.dto.ApplicationUserDto;
import ch.zli.m223.dto.LoginDto;
import ch.zli.m223.service.AuthService;
import jakarta.ws.rs.core.MediaType;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;


@Path("/auth")
@Tag(name = "Auth", description = "Handling of auth")
public class AuthController {

    @Inject
    AuthService authService;

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.TEXT_PLAIN)
    public Response login(@NotNull @Valid LoginDto user) {
        String token = authService.login(user.getUsername(), user.getPassword());

        return Response.ok(token).build();
    }

    @POST
    @Path("/register")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.TEXT_PLAIN)
    public Response register(@NotNull @Valid ApplicationUserDto user) {

        String token = authService.register(user.getUsername(), user.getPassword(), user.getRoleIds());

        return Response.status(Response.Status.CREATED)
            .entity(token)
            .build();
    }

}
