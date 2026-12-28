package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.yearup.models.OrderLineItem;

// Handles database operations for order line items.
public interface OrderLineItemRepository extends JpaRepository<OrderLineItem, Integer> {
}
