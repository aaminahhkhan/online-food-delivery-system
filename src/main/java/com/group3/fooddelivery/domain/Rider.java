package com.group3.fooddelivery.domain;

public class Rider {
    private final String name;
    private boolean online = true;
    private Order activeOrder;

    public Rider(String name) { this.name = name; }
    public String getName() { return name; }
    public void setOnline(boolean online) { this.online = online; }
    public boolean isAvailable() { return online && activeOrder == null; }
    public Order getActiveOrder() { return activeOrder; }

    public void take(Order order) {
        if (!isAvailable()) throw new OrderException(name + " is not available");   // BR-07
        activeOrder = order;
    }
    public void release() { activeOrder = null; }
}
