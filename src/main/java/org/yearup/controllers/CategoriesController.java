package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Category;
import org.yearup.models.Product;
import org.yearup.service.CategoryService;
import org.yearup.service.ProductService;
import java.util.List;

// Handles HTTP requests for categories and products.
// @RestController allows the controller to return data as JSON.
// @RequestMapping sets the URL to /categories.
// @CrossOrigin allows the frontend to communicate with the API.
@RestController
@RequestMapping("/categories")
@CrossOrigin
public class CategoriesController
{
    private CategoryService categoryService;
    private ProductService productService;


    // Constructor injection to category and product services.
    public CategoriesController(CategoryService categoryService, ProductService productService) {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    // GET /categories - Returns all categories.
    // Everyone can access this endpoint without authentication.
    @GetMapping
    @PreAuthorize("permitAll()")
    public List<Category> getAll()
    {
        // Return all categories.
        return categoryService.getAllCategories();
    }

    // GET /categories/{id} - Returns a category by its id.
    // Everyone can access this endpoint without authentication.
    @GetMapping("/{id}")
    @PreAuthorize("permitAll()")
    public Category getById(@PathVariable int id)
    {
        // Get the category by id.
        // Return 404 if the category does not exist.
        Category category = categoryService.getById(id);
        if (category == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No category with id " + id);
        }
        return category;
    }

    // GET /categories/{categoryId}/products
    // Returns all products to category.
    // Everyone can access this endpoint without authentication.
    @GetMapping("{categoryId}/products")
    @PreAuthorize("permitAll()")
    public List<Product> getProductsById(@PathVariable int categoryId)
    {
        // Get list of product by categoryId.
        return productService.listByCategoryId(categoryId);
    }

    // POST /categories - Creates a new category.
    // Only authenticated users with the ADMIN role can access this endpoint.
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Category> addCategory(@RequestBody Category category)
    {
        // Save the new category and return it with 201 created.
        Category saved = categoryService.create(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT /categories/{id} - Updates an existing category.
    // Only administrators can update categories.
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Category updateCategory(@PathVariable int id, @RequestBody Category category)
    {
        // Return 404 Not Found if the category does not exist.
        Category updated = categoryService.update(id, category);
        if (updated == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No category with id " + id);
        }
        // Return the updated category with 200 OK.
        return updated;
    }


    // DELETE /categories/{id} - Deletes an existing category.
    // Only administrators can delete categories.
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCategory(@PathVariable int id)
    {
        // Check that the category exists before deleting it.
        if (categoryService.getById(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No category with id " + id);
        }
        categoryService.delete(id);

        // Return 204 No Content after deleting the category.
        return ResponseEntity.noContent().build();
    }
}
