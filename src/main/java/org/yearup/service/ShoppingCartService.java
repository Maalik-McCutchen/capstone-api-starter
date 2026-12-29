package org.yearup.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;
import java.util.List;

// Handles shopping cart CRUD operations.
@Service
public class ShoppingCartService
{
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    // Constructor injection to the cart repository and product service.
    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    // Get and build the shopping cart for a user.
    public ShoppingCart getByUserId(int userId)
    {
        // Get the user's cart items.
        List<CartItem> cartItems = shoppingCartRepository.findByUserId(userId);
        ShoppingCart shoppingCart = new ShoppingCart();

        // Loop through each cart item and get its product.
        for (CartItem cartItem : cartItems) {
            Product product = productService.getById(cartItem.getProductId());

            // Skip the cart item if its product does not exist.
            if (product == null) {
                continue;
            }

            // Build a shopping cart item containing the product and its quantity.
            ShoppingCartItem shoppingCartItem = new ShoppingCartItem();
            shoppingCartItem.setProduct(product);
            shoppingCartItem.setQuantity(cartItem.getQuantity());

            // Add the completed item to the shopping cart.
            shoppingCart.add(shoppingCartItem);
        }
        return shoppingCart;
    }

    // Adds a product to the user's shopping cart or increases its quantity.
    public ShoppingCart addProduct(int userId, int productId) {
        Product product = productService.getById(productId);

        // Return null if the requested product does not exist.
        if (product == null) {
            return null;
        }

        // Check if the product is already in the user's cart.
        CartItem existing = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        if (existing == null) {

            // Create a new cart item with a quantity of 1.
            existing = new CartItem();
            existing.setUserId(userId);
            existing.setProductId(productId);
            existing.setQuantity(1);
        } else {

            // Increase the quantity instead of creating a duplicate cart item.
            existing.setQuantity(existing.getQuantity() + 1);
        }

        // Save the cart item and return the updated shopping cart.
        shoppingCartRepository.save(existing);
        return getByUserId(userId);
    }

    // Bonus feature: updates the quantity of an existing shopping cart item.
    public ShoppingCart updateQuantity(int userId, int productId, int quantity) {

        CartItem existing = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        // Return null if the product is not in the user's cart.
        if (existing == null) {
            return null;
        }

        // Replace the current quantity with the requested quantity.
        existing.setQuantity(quantity);

        // Save the changes and return the updated shopping cart.
        shoppingCartRepository.save(existing);
        return getByUserId(userId);
    }

    // Removes all items from the user's shopping cart.
    // @Transactional clearCart runs within a database. Changes are rolled back if a runtime exception occurs.
    @Transactional
    public ShoppingCart clearCart(int userId) {

        // Delete only the cart items to the user.
        shoppingCartRepository.deleteByUserId(userId);

        // Return the now-empty shopping cart.
        return getByUserId(userId);
    }
}
