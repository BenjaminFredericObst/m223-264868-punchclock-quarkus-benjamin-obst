package ch.zli.m223.service;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import ch.zli.m223.model.Category;
import ch.zli.m223.repository.CategoryRepository;

@ApplicationScoped
public class CategoryService {
    @Inject
    private CategoryRepository categoryRepository;

    @Transactional
    public Category createCategory(Category category) {
        categoryRepository.persist(category);
        return category;
    }

    public List<Category> findAll() {
        return categoryRepository.listAll();
    }

    @Transactional
    public Category updateCategory(long id, Category category) {

        Category existingCategory = categoryRepository.findById(id);
            
        if (category == null || category.getTitle() == null) {
            throw new NotFoundException("Must contain category and title");
        }

        if (categoryRepository.findById(id) == null) {
            throw new NotFoundException("Category not found");
        }

        existingCategory.setTitle(category.getTitle());
        return existingCategory;
    }

    @Transactional
    public void deleteCategory(long id) {
        if (!categoryRepository.deleteById(id)) {
            throw new NotFoundException("Category not found");
        }
    }
}
