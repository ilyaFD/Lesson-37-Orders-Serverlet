package org.example.model;

import java.time.LocalDate;
import java.util.List;

public class Order {
    private Long id;
    private LocalDate date;
    private int cost;
    private List<Product> products;

    public Order(Long id, LocalDate date, int cost,  List<Product> products) {
        this.id = id;
        this.date = date;
        this.cost = cost;
        this.products = products;
    }

    public Long getId() {
        return id;
    }
    public LocalDate getDate() {
        return date;
    }

    public int getCost() {
        return cost;
    }

    public List<Product> getProducts() {
        return products;
    }

    public int calculateCost() {
        return products.stream()
                .mapToInt(Product::getCost)
                .sum();
    }

    public void setCost(int cost) {
        this.cost = cost;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setDate (LocalDate date) {
        this.date = date;
    }
    public void setProducts(List<Product> products) {
        this.products = products;
    }
}
