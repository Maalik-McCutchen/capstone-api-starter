package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Order;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.service.OrderService;
import org.yearup.service.UserService;
import java.security.Principal;

// Handles checkout requests and requires users to be logged in.
// @RestController allows the controller to return data as JSON.
// @RequestMapping sets the URL to /orders.
// @CrossOrigin allows the frontend to communicate with the API.
// All endpoints require the user to be authenticated.
@RestController
@RequestMapping("/orders")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class OrdersController {

    private final OrderService orderService;
    private final UserService userService;

    // Constructor injection to the order and user services.
    public OrdersController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    // POST /orders - Converts the user's shopping cart into an order.
    @PostMapping
    public ResponseEntity<Order> checkOut(Principal principal) {

        // Gets the authenticated username from the Principal object.
        String userName = principal.getName();

        // Find the user in the database and get their id.
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        // Convert the user's shopping cart into an order.
        Order order = orderService.checkout(userId);

        // Return 400 Bad Request if the shopping cart is empty.
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shopping cart is empty");
        }

        // Return the created order with 201 created.
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }
}
