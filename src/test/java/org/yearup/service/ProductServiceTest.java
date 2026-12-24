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

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository);
    }

    @Test
    void search_NoFilters_ReturnsAllProducts() {
        // Arrange
        Product product1 = new Product(1, "Spider-Man 2", new BigDecimal("69.99"),1, "Action game", "PS5", 10, true, "spiderman.jpg");
        Product product2 = new Product(2, "God of War", new BigDecimal("59.99"),1, "Adventure game", "PS5", 5, false, "godofwar.jpg");
        when(productRepository.findAll()).thenReturn(List.of(product1, product2));

        // Act
        List<Product> result = productService.search(null, null, null, null);

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.contains(product1));
        assertTrue(result.contains(product2));
    }

    @Test
    void update_ExistingProduct_SavesUpdatedStock() {
        // Arrange
        Product existingProduct = new Product(1, "Spider-Man 2", new BigDecimal("69.99"),1, "Action game", "PS5", 7, true, "spiderman.jpg");
        Product updatedProduct = new Product(1, "Spider-Man 2", new BigDecimal("69.99"),1, "Action game", "PS5", 42, true, "spiderman.jpg");
        when(productRepository.findById(1)).thenReturn(Optional.of(existingProduct));
        when(productRepository.save(existingProduct)).thenReturn(existingProduct);

        // Act
        Product result = productService.update(1, updatedProduct);

        // Assert
        assertEquals(42, result.getStock());
        assertEquals(1, result.getProductId());
        verify(productRepository).save(existingProduct);
    }

}