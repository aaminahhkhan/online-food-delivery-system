package com.group3.fooddelivery.domain;

public class Payment {
    private final int amount;
    private final PaymentMethod method;
    private PaymentStatus status;

    public Payment(int amount, PaymentMethod method, PaymentStatus status) {
        this.amount = amount;
        this.method = method;
        this.status = status;
    }
    public int getAmount() { return amount; }
    public PaymentMethod getMethod() { return method; }
    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }
}
