package com.group3.fooddelivery;

import com.group3.fooddelivery.domain.*;
import com.group3.fooddelivery.notify.OrderEvents;
import com.group3.fooddelivery.payment.*;
import com.group3.fooddelivery.service.*;
import java.time.*;

/** Shared set-up for the tests. */
class TestData {
    static class MutableClock extends Clock {
        Instant now = Instant.parse("2027-01-01T10:00:00Z");
        @Override public Instant instant() { return now; }
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        void forward(Duration d) { now = now.plus(d); }
    }
    static class FakeGateway implements PaymentGateway {
        boolean chargeWorks = true;
        boolean refundWorks = true;
        @Override public boolean charge(int amount) { return chargeWorks; }
        @Override public boolean refund(int amount) { return refundWorks; }
    }

    final MutableClock clock = new MutableClock();
    final FakeGateway gateway = new FakeGateway();
    final OrderRepository repository = new OrderRepository();
    final PaymentFactory payments = new PaymentFactory(gateway);
    final OrderEvents events = new OrderEvents();
    final RiderAssigner assigner = new RiderAssigner();
    final PlaceOrderService ordering = new PlaceOrderService(repository, payments, events, clock);
    final RestaurantOrderService kitchen =
            new RestaurantOrderService(repository, payments, assigner, events, clock);
    final Restaurant restaurant = new Restaurant("Cafe");
    final MenuItem meal = new MenuItem("Meal", 300);
    final MenuItem snack = new MenuItem("Snack", 299);
    final Customer customer = new Customer("Sara", "0300", "sara@example.com");
    final Rider rider = new Rider("Bilal");

    TestData() {
        restaurant.addItem(meal);
        restaurant.addItem(snack);
        assigner.register(rider);
    }
    Order order(int quantity, PaymentMethod method) {
        customer.getCart().add(restaurant, meal, quantity);
        return ordering.placeOrder(customer, "Hostel 2", method);
    }
}
