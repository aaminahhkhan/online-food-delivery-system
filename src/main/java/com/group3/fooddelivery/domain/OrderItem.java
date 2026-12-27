package com.group3.fooddelivery.domain;

public record OrderItem(MenuItem item, int quantity, int unitPrice) {
    public int lineTotal() { return unitPrice * quantity; }
}
