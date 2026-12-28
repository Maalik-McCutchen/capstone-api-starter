package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;
import java.security.Principal;

// Handles HTTP requests for shopping cart and user.
// @RestController allows the controller to return data as JSON.
// @RequestMapping sets the URL to /cart.
// @CrossOrigin allows the frontend to communicate with the API.
// All endpoints require the user to be authenticated.
@RestController
@RequestMapping("/cart")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ShoppingCartController
{
    private final ShoppingCartService shoppingCartService;
    private final UserService userService;

    // Constructor injection to the shopping cart and user services.
    public ShoppingCartController(ShoppingCartService shoppingCartService, UserService userService) {
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
    }

    // GET /cart - Returns the logged in user's shopping cart.
    @GetMapping
    public ShoppingCart getCart(Principal principal)
    {
        // Gets the authenticated username from the Principal object.
        String userName = principal.getName();

        // Find the user in the database and get their id.
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        // Return the user's shopping cart with 200 ok.
        return shoppingCartService.getByUserId(userId);
    }

    // POST /cart/products/{productId}
    // Adds a product to the cart or increases its existing quantity.
    @PostMapping("/products/{productId}")
    public ResponseEntity<ShoppingCart> addProduct(Principal principal, @PathVariable int productId) {

        // Gets the authenticated username from the Principal object.
        String userName = principal.getName();

        // Find the user in the database and get their id.
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        // Add the product to the user's shopping cart.
        ShoppingCart saved = shoppingCartService.addProduct(userId, productId);

        // Return 404 not found if the product does not exist.
        if (saved == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No product with id " + productId);
        }

        // Return the updated shopping cart with 201 created.
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT /cart/products/{productId}
    // Bonus feature: updates the quantity of an existing cart item.
    @PutMapping("/products/{productId}")
    public ShoppingCart updateQuantity(Principal principal, @PathVariable int productId, @RequestBody ShoppingCartItem shoppingCartItem) {

        // Gets the authenticated username from the Principal object.
        String userName = principal.getName();

        // Find the user in the database and get their id.
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        // Gets the quantity from the request body.
        int quantity = shoppingCartItem.getQuantity();

        // Return 400 if the quantity is zero or negative.
        if (quantity <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be greater than zero");
        }

        // Update the quantity of the product.
        ShoppingCart updated = shoppingCartService.updateQuantity(userId, productId, quantity);

        // Return 404 if the product is not in the user's cart.
        if (updated == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product with id " + productId + " was not found in your shopping cart");
        }

        // Return the updated shopping cart with 200 ok.
        return updated;
    }


    // DELETE /cart - Removes all items from the current user's shopping cart.
    @DeleteMapping
    public ShoppingCart clearCart(Principal principal) {

        // Gets the authenticated username from the Principal object.
        String userName = principal.getName();

        // Find the user in the database and get their id.
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        // Clear the user's cart and return the empty cart with 200 ok.
        return shoppingCartService.clearCart(userId);
    }
}
