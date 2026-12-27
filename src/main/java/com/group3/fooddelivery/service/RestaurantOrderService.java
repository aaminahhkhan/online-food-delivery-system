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
        offer(order);
        events.publish(order);
    }

    public void reject(int orderId) {
        close(repository.find(orderId), OrderStatus.REJECTED);
    }

    /** The rider refuses: the order is offered to another rider (UC-04 4a). */
    public void decline(int orderId) {
        Order order = repository.find(orderId);
        assigner.decline(order).ifPresent(rider -> events.publishAssignment(order));
        assignWaiting();
    }

    /** Moves an accepted order on: READY, PICKED_UP, then DELIVERED (FR-18). */
    public void updateStatus(int orderId, OrderStatus next) {
        Order order = repository.find(orderId);
        if (next != OrderStatus.READY && next != OrderStatus.PICKED_UP && next != OrderStatus.DELIVERED)
            throw new OrderException("Use accept or reject instead");
        if (next == OrderStatus.PICKED_UP && order.getRider() == null)
            throw new OrderException("Order has no rider yet");
        order.moveTo(next);
        events.publish(order);
        if (next == OrderStatus.DELIVERED) {
            order.getRider().release();
            assignWaiting();
        }
    }

    /** Run regularly: offers waiting orders to free riders (UC-04 1a). */
    public void assignWaiting() {
        for (Order order : repository.all())
            if (order.getRider() == null && (order.getStatus() == OrderStatus.ACCEPTED
                    || order.getStatus() == OrderStatus.READY))
                offer(order);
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

    private void offer(Order order) {
        assigner.assign(order).ifPresent(rider -> events.publishAssignment(order));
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
