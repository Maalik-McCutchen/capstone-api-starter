package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.yearup.models.Order;

// Handles database operations for customer orders.
public interface OrderRepository extends JpaRepository<Order, Integer> {
}
