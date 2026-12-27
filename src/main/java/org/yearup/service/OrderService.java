package org.yearup.service;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.yearup.models.*;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderLineItemRepository orderLineItemRepository;
    private final ShoppingCartService shoppingCartService;
    private final ProfileService profileService;

    public OrderService(OrderRepository orderRepository, OrderLineItemRepository orderLineItemRepository, ShoppingCartService shoppingCartService, ProfileService profileService) {
        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
        this.shoppingCartService = shoppingCartService;
        this.profileService = profileService;
    }

    @Transactional
    public Order checkout(int userId) {

        ShoppingCart shoppingCart = shoppingCartService.getByUserId(userId);
        if (shoppingCart.getItems().isEmpty()) {
            return null;
        }

        Profile profile = profileService.getByUserId(userId);
        if (profile == null) {
            throw new IllegalStateException("Profile not found for user with id " + userId);
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setDate(LocalDateTime.now());
        order.setAddress(profile.getAddress());
        order.setCity(profile.getCity());
        order.setState(profile.getState());
        order.setZip(profile.getZip());
        order.setShippingAmount(BigDecimal.ZERO);
        Order savedOrder = orderRepository.save(order);

        for (ShoppingCartItem item : shoppingCart.getItems().values()) {

            OrderLineItem orderLineItem = new OrderLineItem();
            orderLineItem.setOrderId(savedOrder.getOrderId());
            orderLineItem.setProductId(item.getProductId());
            orderLineItem.setSalesPrice(item.getProduct().getPrice());
            orderLineItem.setQuantity(item.getQuantity());
            orderLineItem.setDiscount(item.getDiscountPercent());

            orderLineItemRepository.save(orderLineItem);
        }
        shoppingCartService.clearCart(userId);
        return savedOrder;
    }
}
