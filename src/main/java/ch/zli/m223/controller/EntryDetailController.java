package ch.zli.m223.controller;

import java.util.List;

import org.eclipse.microprofile.openapi.annotations.Operation;

import ch.zli.m223.dto.CategoryDto;
import ch.zli.m223.dto.EntryDetailDto;
import ch.zli.m223.dto.TagDto;
import ch.zli.m223.model.Category;
import ch.zli.m223.model.Entry;
import ch.zli.m223.model.Tag;
import ch.zli.m223.service.EntryService;
import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/entry-details")
@Authenticated
@org.eclipse.microprofile.openapi.annotations.tags.Tag(
        name = "Entry details",
        description = "Detailed view of time entries")
public class EntryDetailController {
    @Inject
    EntryService entryService;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Lists entries with category and tags")
    @Transactional
    public List<EntryDetailDto> index() {
        return entryService.findAll().stream().map(EntryDetailController::toDto).toList();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Gets one entry with category and tags")
    @Transactional
    public EntryDetailDto findById(@PathParam("id") Long id) {
        return toDto(entryService.findById(id));
    }

    private static EntryDetailDto toDto(Entry entry) {
        EntryDetailDto dto = new EntryDetailDto();
        dto.setId(entry.getId());
        dto.setCheckIn(entry.getCheckIn());
        dto.setCheckOut(entry.getCheckOut());

        Category category = entry.getCategory();
        if (category != null) {
            CategoryDto categoryDto = new CategoryDto();
            categoryDto.setId(category.getId());
            categoryDto.setTitle(category.getTitle());
            dto.setCategory(categoryDto);
        }

        List<TagDto> tagDtos = entry.getTags().stream().map(EntryDetailController::toDto).toList();
        dto.setTags(tagDtos);
        return dto;
    }

    private static TagDto toDto(Tag tag) {
        TagDto dto = new TagDto();
        dto.setId(tag.getId());
        dto.setTitle(tag.getTitle());
        return dto;
    }
}
