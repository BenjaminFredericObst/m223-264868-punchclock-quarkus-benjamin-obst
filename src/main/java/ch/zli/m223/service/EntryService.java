package ch.zli.m223.service;

import java.util.List;
import java.util.ArrayList;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import ch.zli.m223.model.Entry;
import ch.zli.m223.dto.TimeSummaryDto;
import ch.zli.m223.model.Category;
import ch.zli.m223.model.Tag;
import ch.zli.m223.repository.EntryRepository;
import ch.zli.m223.repository.CategoryRepository;
import ch.zli.m223.repository.TagRepository;

@ApplicationScoped
public class EntryService {
    @Inject
    private EntryRepository entryRepository;

    @Inject
    private CategoryRepository categoryRepository;

    @Inject
    private TagRepository tagRepository;

    @Inject
    private TimeSummaryService timeSummaryService;

    @Transactional
    public Entry createEntry(Entry entry, Long categoryId, List<Long> tagIds) {
        if (entry == null) {
            throw new BadRequestException("Entry is required");
        }

        entry.setCategory(findCategory(categoryId));
        entry.setTags(findTags(tagIds));
        entryRepository.persist(entry);
        return entry;
    }

    public List<Entry> findAll() {
        return entryRepository.listAll();
    }

    @Transactional
    public Entry updateEntry(long id, Entry entry, Long categoryId, List<Long> tagIds) {
        if (entry == null || entry.getCheckIn() == null || entry.getCheckOut() == null) {
            throw new BadRequestException("Entry, checkIn and checkOut are required");
        }

        Entry existingEntry = entryRepository.findById(id);

        if (existingEntry == null) {
            throw new NotFoundException("Entry not found");
        }

        existingEntry.setCategory(findCategory(categoryId));
        existingEntry.setTags(findTags(tagIds));
        existingEntry.setCheckIn(entry.getCheckIn());
        existingEntry.setCheckOut(entry.getCheckOut());
        return existingEntry;
    }

    public Entry findById(long id) {
        Entry entry = entryRepository.findById(id);
        if (entry == null) {
            throw new NotFoundException("Entry not found");
        }
        return entry;
    }

    @Transactional
    public void deleteEntry(long id) {
        if (!entryRepository.deleteById(id)) {
            throw new NotFoundException("Entry not found");
        }
    }

    public List<TimeSummaryDto> getTimeSummaries() {
        return timeSummaryService.calculateSummaryPerDay(entryRepository.listAll());
    }

    private List<Tag> findTags(List<Long> tagIds) {
        if (tagIds == null) {
            return List.of();
        }

        List<Tag> existingTags = new ArrayList<>(tagIds.size());

        for (Long tagId : tagIds) {
            if (tagId == null) {
                throw new BadRequestException("tagIds must not contain null");
            }

            Tag existingTag = tagRepository.findById(tagId);
            if (existingTag == null) {
                throw new NotFoundException("Tag not found: " + tagId);
            }

            existingTags.add(existingTag);
        }

        return existingTags;

    }

    private Category findCategory(Long categoryId) {
        if (categoryId == null) {
            return null;
        }

        Category existingCategory = categoryRepository.findById(categoryId);

        if (existingCategory == null) {
            throw new NotFoundException("Category not found: " + categoryId);
        }

        return existingCategory;
    }
}
