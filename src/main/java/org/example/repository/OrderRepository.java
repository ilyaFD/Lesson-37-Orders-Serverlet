package org.example.repository;
import org.example.model.Order;

import java.util.Optional;

public interface OrderRepository {
    void createOrder(Order order);
    Optional<Order> getOrder(Long id);
    void updateOrder(Order newOrder);
    void deleteOrder(Long id);
    Long getNextId();
}
