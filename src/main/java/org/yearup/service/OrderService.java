package org.yearup.service;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.yearup.models.*;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// Handles converting a user's shopping cart into an order.
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderLineItemRepository orderLineItemRepository;
    private final ShoppingCartService shoppingCartService;
    private final ProfileService profileService;

    // Constructor injection to the repositories and services needed for checkout.
    public OrderService(OrderRepository orderRepository, OrderLineItemRepository orderLineItemRepository, ShoppingCartService shoppingCartService, ProfileService profileService) {
        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
        this.shoppingCartService = shoppingCartService;
        this.profileService = profileService;
    }

    // Converts the user's shopping cart into an order with order line items.
    // @Transactional keeps the checkout operations within a single database transaction.
    // If a runtime exception happens the database changes are rolled back.
    @Transactional
    public Order checkout(int userId) {

        // Gets the user's shopping cart.
        ShoppingCart shoppingCart = shoppingCartService.getByUserId(userId);

        // Prevent checkout if the shopping cart is empty.
        if (shoppingCart.getItems().isEmpty()) {
            return null;
        }

        // Gets the user's profile for shipping address information.
        Profile profile = profileService.getByUserId(userId);

        // Prevent create order if the user's profile does not exist.
        if (profile == null) {
            throw new IllegalStateException("Profile not found for user with id " + userId);
        }

        // Create a new order with the user's id, current date, and shipping address.
        Order order = new Order();
        order.setUserId(userId);
        order.setDate(LocalDateTime.now());
        order.setAddress(profile.getAddress());
        order.setCity(profile.getCity());
        order.setState(profile.getState());
        order.setZip(profile.getZip());

        // Set shipping to zero since shipping cost is not calculated.
        order.setShippingAmount(BigDecimal.ZERO);

        // Save the order to the database and get its order id.
        Order savedOrder = orderRepository.save(order);

        // Convert each shopping cart item into its own order line item.
        for (ShoppingCartItem item : shoppingCart.getItems().values()) {

            OrderLineItem orderLineItem = new OrderLineItem();

            // Link the line item to the new order.
            orderLineItem.setOrderId(savedOrder.getOrderId());

            // Store the purchased product, price, quantity, and discount at checkout.
            orderLineItem.setProductId(item.getProductId());
            orderLineItem.setSalesPrice(item.getProduct().getPrice());
            orderLineItem.setQuantity(item.getQuantity());
            orderLineItem.setDiscount(item.getDiscountPercent());

            // Save the individual order line item to the database.
            orderLineItemRepository.save(orderLineItem);
        }

        // Clear the user's shopping cart after saving the order and its line items.
        shoppingCartService.clearCart(userId);

        // Return the new order.
        return savedOrder;
    }
}
