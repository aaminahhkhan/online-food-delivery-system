package com.group3.fooddelivery.service;

import com.group3.fooddelivery.domain.*;
import com.group3.fooddelivery.notify.OrderEvents;
import com.group3.fooddelivery.payment.PaymentFactory;
import java.time.Clock;
import java.time.Duration;

/** UC-02 Accept or Reject Order. */
public class RestaurantOrderService {
    public static final Duration RESPONSE_LIMIT = Duration.ofMinutes(10);   // BR-05

    private final OrderRepository repository;
    private final PaymentFactory payments;
    private final RiderAssigner assigner;
    private final OrderEvents events;
    private final Clock clock;

    public RestaurantOrderService(OrderRepository repository, PaymentFactory payments,
                                  RiderAssigner assigner, OrderEvents events, Clock clock) {
        this.repository = repository;
        this.payments = payments;
        this.assigner = assigner;
        this.events = events;
        this.clock = clock;
    }

    public void accept(int orderId) {
        Order order = repository.find(orderId);
        if (isExpired(order)) {
            close(order, OrderStatus.CANCELLED);
            throw new OrderException("Order expired");
        }
        order.moveTo(OrderStatus.ACCEPTED);
        assigner.assign(order);
        events.publish(order);
    }

    public void reject(int orderId) {
        close(repository.find(orderId), OrderStatus.REJECTED);
    }

    /** Run regularly: cancels orders the restaurant did not answer. */
    public int cancelExpired() {
        int count = 0;
        for (Order order : repository.all()) {
            if (isExpired(order)) {
                close(order, OrderStatus.CANCELLED);
                count++;
            }
        }
        return count;
    }

    private boolean isExpired(Order order) {
        return order.getStatus() == OrderStatus.PLACED
                && Duration.between(order.getPlacedAt(), clock.instant()).compareTo(RESPONSE_LIMIT) >= 0;
    }

    private void close(Order order, OrderStatus end) {
        order.moveTo(end);
        payments.create(order.getPayment().getMethod()).refund(order.getPayment());
        events.publish(order);
    }
}
