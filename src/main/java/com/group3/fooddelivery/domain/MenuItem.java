package com.group3.fooddelivery.domain;

public class MenuItem {
    private final String name;
    private final int price; // rupees
    private boolean available = true;

    public MenuItem(String name, int price) {
        if (price <= 0) throw new OrderException("Price must be positive");
        this.name = name;
        this.price = price;
    }
    public String getName() { return name; }
    public int getPrice() { return price; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}
