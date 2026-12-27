package com.group3.fooddelivery.domain;

public record OrderItem(MenuItem item, int quantity, int unitPrice) {
    public static OrderItem from(CartItem line) {
        return new OrderItem(line.item(), line.quantity(), line.item().getPrice());
    }
    public int lineTotal() { return unitPrice * quantity; }
}
