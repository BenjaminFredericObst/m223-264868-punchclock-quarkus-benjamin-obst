package ch.zli.m223.service;

import java.util.List;

import ch.zli.m223.model.Tag;
import ch.zli.m223.repository.TagRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class TagService {
    @Inject
    TagRepository tagRepository;

    @Transactional
    public Tag createTag(Tag tag) {
        tagRepository.persist(tag);
        return tag;
    }

    public List<Tag> findAll() {
        return tagRepository.listAll();
    }

    @Transactional
    public Tag updateTag(Long id, Tag tag) {

        if (tag == null || tag.getTitle() == null) {
            throw new NotFoundException("Must contain Tag and title");
        }

        Tag existingTag = tagRepository.findById(id);

        if (existingTag == null) {
            throw new NotFoundException("Tag not found");
        }

        existingTag.setTitle(tag.getTitle());
        return existingTag;
    }

    @Transactional
    public void deleteTag(Long id) {
        if (!tagRepository.deleteById(id)) {
            throw new NotFoundException("Tag not found");
        }
    }
}
