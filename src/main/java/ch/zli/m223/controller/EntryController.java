package ch.zli.m223.controller;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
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

import org.eclipse.microprofile.openapi.annotations.Operation;

import ch.zli.m223.dto.EntryDto;
import ch.zli.m223.model.Entry;
import ch.zli.m223.model.Tag;
import ch.zli.m223.service.EntryService;
import io.quarkus.security.Authenticated;
import io.smallrye.common.constraint.NotNull;

@Path("/entries")
@Authenticated
@org.eclipse.microprofile.openapi.annotations.tags.Tag(name = "Entries", description = "Handling of entries")
public class EntryController {

    @Inject
    EntryService entryService;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Index all Entries.", description = "Returns a list of all entries.")
    @Transactional
    public List<EntryDto> index() {
        return entryService.findAll().stream().map(EntryController::toDto).toList();
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Creates a new entry.", description = "Creates a new entry and returns the newly added entry.")
    @Transactional
    public EntryDto create(@NotNull @Valid EntryDto entry) {
        return toDto(entryService.createEntry(toEntry(entry), entry.getCategoryId(), entry.getTagIds()));
    }

    @PUT
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Updates an entry.", description = "Replaces check-in and check-out of an existing entry.")
    @Transactional
    public EntryDto update(@PathParam("id") Long id, @NotNull @Valid EntryDto entry) {
        return toDto(entryService.updateEntry(id, toEntry(entry), entry.getCategoryId(), entry.getTagIds()));
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Deletes an entry.", description = "Deletes an existing entry by its ID.")
    public Response delete(@PathParam("id") Long id) {
        entryService.deleteEntry(id);
        return Response.noContent().build();
    }

    private static Entry toEntry(EntryDto dto) {
        if (dto == null) {
            return null;
        }

        Entry entry = new Entry();
        entry.setCheckIn(dto.getCheckIn());
        entry.setCheckOut(dto.getCheckOut());
        return entry;
    }

    private static EntryDto toDto(Entry entry) {
        if (entry == null) {
            return null;
        }

        EntryDto dto = new EntryDto();
        dto.setId(entry.getId());
        dto.setCheckIn(entry.getCheckIn());
        dto.setCheckOut(entry.getCheckOut());
        dto.setCategoryId(entry.getCategory() == null ? null : entry.getCategory().getId());
        dto.setTagIds(entry.getTags().stream().map(Tag::getId).toList());
        return dto;
    }
}
