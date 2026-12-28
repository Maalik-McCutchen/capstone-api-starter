package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;
import java.util.List;

// Handles category CRUD operations.
@Service
public class CategoryService
{
    private final CategoryRepository categoryRepository;

    // Constructor injection to category repository.
    public CategoryService(CategoryRepository categoryRepository)
    {
        this.categoryRepository = categoryRepository;
    }

    // get all categories
    public List<Category> getAllCategories()
    {
        return categoryRepository.findAll();
    }

    // get category by id
    public Category getById(int categoryId)
    {
        return categoryRepository.findById(categoryId).orElse(null);
    }

    // create a new category
    public Category create(Category category)
    {
        // Reset the id to generate a new one.
        category.setCategoryId(0);
        return categoryRepository.save(category);
    }

    // update category and return the updated category
    public Category update(int categoryId, Category category)
    {
        // Find the existing category before making any changes.
        Category exist = categoryRepository.findById(categoryId).orElse(null);

        // Return null if the category does not exist.
        if (exist == null) {
            return null;
        }
        // Update the category fields.
        exist.setName(category.getName());
        exist.setDescription(category.getDescription());
        return categoryRepository.save(exist);
    }

    // delete category by id
    public void delete(int categoryId)
    {
        categoryRepository.deleteById(categoryId);
    }
}
