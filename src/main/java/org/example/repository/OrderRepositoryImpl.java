package org.example.repository;
import org.example.model.Order;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class OrderRepositoryImpl implements OrderRepository {
    private final List<Order> orders = new ArrayList<>();
    private long nextId = 1;

    @Override
    public void createOrder(Order order) {
        orders.add(order);
    };

    @Override
    public Optional<Order> getOrder(Long id) {
        return orders.stream()
                .filter(order -> Objects.equals(order.getId(), id))
                .findFirst();
    };

    @Override
    public void updateOrder(Order newOrder) {
        orders.replaceAll(order ->
                Objects.equals(order.getId(), newOrder.getId()) ? newOrder : order
        );
    };

    @Override
    public void deleteOrder(Long id) {
        orders.removeIf(order -> Objects.equals(order.getId(), id));
    };



    public Long getNextId() {
        return nextId++;
    }
}
