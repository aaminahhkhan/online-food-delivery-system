package com.group3.fooddelivery.domain;

public class Customer {
    private final String name;
    private final String phone;
    private final Cart cart = new Cart();

    public Customer(String name, String phone) { this.name = name; this.phone = phone; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public Cart getCart() { return cart; }
}
