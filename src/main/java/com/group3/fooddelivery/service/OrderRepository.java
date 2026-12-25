package com.group3.fooddelivery.service;

import com.group3.fooddelivery.domain.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** In-memory storage. */
public class OrderRepository {
    private final Map<Integer, Order> orders = new LinkedHashMap<>();

    public int nextId() { return orders.size() + 1; }
    public void save(Order order) { orders.put(order.getId(), order); }
    public Order find(int id) {
        Order order = orders.get(id);
        if (order == null) throw new OrderException("No order #" + id);
        return order;
    }
    public List<Order> all() { return new ArrayList<>(orders.values()); }
}
