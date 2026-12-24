package org.yearup.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.List;

@Service
public class ShoppingCartService
{
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    public ShoppingCart getByUserId(int userId)
    {
        // load the user's cart rows, look up each product, and build the ShoppingCart
        List<CartItem> cartItems = shoppingCartRepository.findByUserId(userId);
        ShoppingCart shoppingCart = new ShoppingCart();

        for (CartItem cartItem : cartItems) {
            Product product = productService.getById(cartItem.getProductId());

            if (product == null) {
                continue;
            }

            ShoppingCartItem shoppingCartItem = new ShoppingCartItem();
            shoppingCartItem.setProduct(product);
            shoppingCartItem.setQuantity(cartItem.getQuantity());

            shoppingCart.add(shoppingCartItem);
        }
        return shoppingCart;
    }

    // add additional methods here

    public ShoppingCart addProduct(int userId, int productId) {
        Product product = productService.getById(productId);

        if (product == null) {
            return null;
        }

        CartItem existing = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        if (existing == null) {
            existing = new CartItem();
            existing.setUserId(userId);
            existing.setProductId(productId);
            existing.setQuantity(1);
        } else {
            existing.setQuantity(existing.getQuantity() + 1);
        }

        shoppingCartRepository.save(existing);
        return getByUserId(userId);
    }

    public ShoppingCart updateQuantity(int userId, int productId, int quantity) {

        CartItem existing = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        if (existing == null) {
            return null;
        }

        existing.setQuantity(quantity);
        shoppingCartRepository.save(existing);
        return getByUserId(userId);
    }

    @Transactional
    public ShoppingCart clearCart(int userId) {

        shoppingCartRepository.deleteByUserId(userId);
        return getByUserId(userId);
    }
}
