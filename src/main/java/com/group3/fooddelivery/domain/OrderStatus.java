package com.group3.fooddelivery.domain;

public enum OrderStatus {
    PLACED, ACCEPTED, REJECTED, CANCELLED, READY, PICKED_UP, DELIVERED;

    public boolean canMoveTo(OrderStatus next) {
        return switch (this) {
            case PLACED -> next == ACCEPTED || next == REJECTED || next == CANCELLED;
            case ACCEPTED -> next == READY;
            case READY -> next == PICKED_UP;
            case PICKED_UP -> next == DELIVERED;
            default -> false;
        };
    }
}
