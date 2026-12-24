package com.group3.fooddelivery.domain;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Cart {
    public static final int MAX_QUANTITY = 20;          // BR-03
    private Restaurant restaurant;
    private final Map<MenuItem, Integer> items = new LinkedHashMap<>();

    public void add(Restaurant from, MenuItem item, int quantity) {
        if (restaurant != null && restaurant != from)
            throw new OrderException("A cart can hold one restaurant only");      // BR-02
        if (!from.getMenu().contains(item))
            throw new OrderException("Item is not on this menu");
        if (!item.isAvailable())
            throw new OrderException(item.getName() + " is not available");
        int total = items.getOrDefault(item, 0) + quantity;
        if (quantity < 1 || total > MAX_QUANTITY)
            throw new OrderException("Quantity must be 1 to " + MAX_QUANTITY);
        restaurant = from;
        items.put(item, total);
    }
    public void remove(MenuItem item) {
        items.remove(item);
        if (items.isEmpty()) restaurant = null;
    }
    public void clear() { items.clear(); restaurant = null; }
    public Restaurant getRestaurant() { return restaurant; }
    public boolean isEmpty() { return items.isEmpty(); }
    public List<CartItem> getItems() {
        List<CartItem> list = new ArrayList<>();
        items.forEach((item, qty) -> list.add(new CartItem(item, qty)));
        return list;
    }
    public int subtotal() {
        return getItems().stream().mapToInt(CartItem::lineTotal).sum();
    }
}
