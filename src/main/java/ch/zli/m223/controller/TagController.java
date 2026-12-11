package ch.zli.m223.controller;

import java.util.List;

import org.eclipse.microprofile.openapi.annotations.Operation;

import ch.zli.m223.dto.TagDto;
import ch.zli.m223.model.Tag;
import ch.zli.m223.service.TagService;
import io.quarkus.security.Authenticated;
import io.smallrye.common.constraint.NotNull;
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

@Path("/tags")
@Authenticated
@org.eclipse.microprofile.openapi.annotations.tags.Tag(name = "Tags", description = "Handling of tags")
public class TagController {

    @Inject
    TagService tagService;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Index all Tags", description = "Return a list of all Tags")
    public List<TagDto> index() {
        return tagService.findAll().stream().map(TagController::toDto).toList();
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Creates a new Tag", description = "Creates a new Tag and returns it")
    public TagDto create(@NotNull TagDto tag) {
        return toDto(tagService.createTag(toTag(tag)));
    }

    @PUT
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Updates an tag", description = "Replaces an title of an exisitng tag")
    public TagDto update(@PathParam("id") Long id, @NotNull TagDto tag) {
        return toDto(tagService.updateTag(id, toTag(tag)));
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Deletes an tag", description = "Deletes an existing tag by its ID")
    public Response delete(@PathParam("id") Long id) {
        tagService.deleteTag(id);
        return Response.noContent().build();

    }

    private static Tag toTag(TagDto dto) {
        if (dto == null) {
            return null;
        }

        Tag tag = new Tag();
        tag.setTitle(dto.getTitle());
        return tag;
    }

    private static TagDto toDto(Tag tag) {
        if (tag == null) {
            return null;
        }

        TagDto dto = new TagDto();
        dto.setId(tag.getId());
        dto.setTitle(tag.getTitle());
        return dto;

    }
}