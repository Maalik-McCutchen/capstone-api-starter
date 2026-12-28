package org.yearup.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Mockito allows the service to be tested without connecting to the database.
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    // Creates a mock repository to database operations.
    @Mock
    private ProductRepository productRepository;

    private ProductService productService;

    // Creates a ProductService before each test using the mock repository.
    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository);
    }

    // Verifies that searching without filters returns both featured and non-featured products.
    @Test
    void search_NoFilters_ReturnsAllProducts() {
        // Arrange - Create one featured product and one non-featured product.
        Product product1 = new Product(1, "Spider-Man 2", new BigDecimal("69.99"),1, "Action game", "PS5", 10, true, "spiderman.jpg");
        Product product2 = new Product(2, "God of War", new BigDecimal("59.99"),1, "Adventure game", "PS5", 5, false, "godofwar.jpg");

        // Repository returning both products.
        when(productRepository.findAll()).thenReturn(List.of(product1, product2));

        // Act - Search for products without applying any filters.
        List<Product> result = productService.search(null, null, null, null);

        // Assert - Verify that both products are included in the results.
        assertEquals(2, result.size());
        assertTrue(result.contains(product1));
        assertTrue(result.contains(product2));
    }

    // Verifies that updating an existing product saves its updated stock quantity.
    @Test
    void update_ExistingProduct_SavesUpdatedStock() {
        // Arrange - Create an existing product with 7 in stock and an updated product with 42.
        Product existingProduct = new Product(1, "Spider-Man 2", new BigDecimal("69.99"),1, "Action game", "PS5", 7, true, "spiderman.jpg");
        Product updatedProduct = new Product(1, "Spider-Man 2", new BigDecimal("69.99"),1, "Action game", "PS5", 42, true, "spiderman.jpg");

        // Finding and saving the existing product.
        when(productRepository.findById(1)).thenReturn(Optional.of(existingProduct));
        when(productRepository.save(existingProduct)).thenReturn(existingProduct);

        // Act - Update the existing product.
        Product result = productService.update(1, updatedProduct);

        // Assert - Verify that the stock changed and the original id.
        assertEquals(42, result.getStock());
        assertEquals(1, result.getProductId());

        // Verify that the repository's save method was called.
        verify(productRepository).save(existingProduct);
    }
}