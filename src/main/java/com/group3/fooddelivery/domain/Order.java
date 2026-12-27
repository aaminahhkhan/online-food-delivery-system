package com.group3.fooddelivery.domain;

import java.time.Instant;
import java.util.List;

public class Order {
    private final int id;
    private final Customer customer;
    private final Restaurant restaurant;
    private final List<OrderItem> items;
    private final int deliveryFee;
    private final String address;
    private final Instant placedAt;
    private final Payment payment;
    private OrderStatus status = OrderStatus.PLACED;
    private Rider rider;

    public Order(int id, Customer customer, Restaurant restaurant, List<CartItem> items,
                 int deliveryFee, String address, Payment payment, Instant placedAt) {
        this.id = id;
        this.customer = customer;
        this.restaurant = restaurant;
        this.items = items.stream().map(line -> new OrderItem(line.item(), line.quantity(), line.item().getPrice())).toList();
        this.deliveryFee = deliveryFee;
        this.address = address;
        this.payment = payment;
        this.placedAt = placedAt;
    }
    public int total() { return items.stream().mapToInt(OrderItem::lineTotal).sum() + deliveryFee; }

    public void moveTo(OrderStatus next) {
        if (!status.canMoveTo(next))
            throw new OrderException("Cannot move from " + status + " to " + next);
        status = next;
    }
    public int getId() { return id; }
    public Customer getCustomer() { return customer; }
    public Restaurant getRestaurant() { return restaurant; }
    public List<OrderItem> getItems() { return items; }
    public String getAddress() { return address; }
    public Instant getPlacedAt() { return placedAt; }
    public Payment getPayment() { return payment; }
    public OrderStatus getStatus() { return status; }
    public Rider getRider() { return rider; }
    public void setRider(Rider rider) { this.rider = rider; }
}

