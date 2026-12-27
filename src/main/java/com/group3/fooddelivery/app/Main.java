package com.group3.fooddelivery.app;

import com.group3.fooddelivery.domain.*;
import com.group3.fooddelivery.notify.*;
import com.group3.fooddelivery.payment.*;
import com.group3.fooddelivery.service.*;
import java.time.Clock;

/** Console demo for the presentation. */
public class Main {
    public static void main(String[] args) {
        OrderRepository repository = new OrderRepository();
        PaymentFactory payments = new PaymentFactory(new SimulatedGateway());
        OrderEvents events = new OrderEvents();
        events.subscribe(new ConsoleNotifier());
        RiderAssigner assigner = new RiderAssigner();
        assigner.register(new Rider("Bilal"));
        Clock clock = Clock.systemUTC();
        PlaceOrderService ordering = new PlaceOrderService(repository, payments, events, clock);
        RestaurantOrderService kitchen =
                new RestaurantOrderService(repository, payments, assigner, events, clock);

        Restaurant restaurant = new Restaurant("Campus Cafe");
        MenuItem biryani = new MenuItem("Chicken Biryani", 350);
        MenuItem drink = new MenuItem("Soft Drink", 100);
        restaurant.addItem(biryani);
        restaurant.addItem(drink);
        Customer customer = new Customer("Sara", "0300-0000000", "sara@example.com");

        System.out.println("1. Order below the minimum");
        customer.getCart().add(restaurant, drink, 1);
        try {
            ordering.placeOrder(customer, "Hostel 2", PaymentMethod.CASH_ON_DELIVERY);
        } catch (OrderException e) {
            System.out.println("  Refused: " + e.getMessage());
        }

        System.out.println("2. Valid order, paid online, accepted and delivered");
        customer.getCart().add(restaurant, biryani, 2);
        Order first = ordering.placeOrder(customer, "Hostel 2", PaymentMethod.ONLINE);
        System.out.println("  Total: Rs. " + first.total());
        kitchen.accept(first.getId());
        System.out.println("  Rider: " + first.getRider().getName());
        kitchen.updateStatus(first.getId(), OrderStatus.READY);
        kitchen.updateStatus(first.getId(), OrderStatus.PICKED_UP);
        kitchen.updateStatus(first.getId(), OrderStatus.DELIVERED);

        System.out.println("3. Restaurant rejects, money is refunded");
        customer.getCart().add(restaurant, biryani, 1);
        Order second = ordering.placeOrder(customer, "Hostel 2", PaymentMethod.ONLINE);
        kitchen.reject(second.getId());
        System.out.println("  Payment: " + second.getPayment().getStatus());
    }
}
