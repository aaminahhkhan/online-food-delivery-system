package com.group3.fooddelivery.domain;

public record CartItem(MenuItem item, int quantity) {
    public int lineTotal() { return item.getPrice() * quantity; }
}
