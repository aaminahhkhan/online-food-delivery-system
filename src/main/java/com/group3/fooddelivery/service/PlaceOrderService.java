package com.group3.fooddelivery.service;

import com.group3.fooddelivery.domain.*;
import com.group3.fooddelivery.notify.OrderEvents;
import com.group3.fooddelivery.payment.PaymentFactory;
import java.time.Clock;
import java.util.List;

/** UC-01 Place Order. */
public class PlaceOrderService {
    public static final int MIN_ORDER = 300;       // BR-01
    public static final int DELIVERY_FEE = 100;    // BR-10

    private final OrderRepository repository;
    private final PaymentFactory payments;
    private final OrderEvents events;
    private final Clock clock;

    public PlaceOrderService(OrderRepository repository, PaymentFactory payments,
                             OrderEvents events, Clock clock) {
        this.repository = repository;
        this.payments = payments;
        this.events = events;
        this.clock = clock;
    }

    public Order placeOrder(Customer customer, String address, PaymentMethod method) {
        Cart cart = customer.getCart();
        if (cart.isEmpty()) throw new OrderException("Cart is empty");
        if (cart.subtotal() < MIN_ORDER)
            throw new OrderException("Minimum order is Rs. " + MIN_ORDER);
        if (address == null || address.isBlank())
            throw new OrderException("Delivery address is required");
        for (CartItem line : cart.getItems())
            if (!line.item().isAvailable())
                throw new OrderException(line.item().getName() + " is not available");

        Payment payment = payments.create(method).pay(cart.subtotal() + DELIVERY_FEE);
        List<OrderItem> items = cart.getItems().stream().map(OrderItem::from).toList();
        Order order = new Order(repository.nextId(), customer, cart.getRestaurant(),
                items, DELIVERY_FEE, address, payment, clock.instant());
        repository.save(order);
        cart.clear();
        events.publish(order);
        return order;
    }
}
