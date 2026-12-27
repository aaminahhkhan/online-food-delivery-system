package com.group3.fooddelivery.notify;

import com.group3.fooddelivery.domain.Order;

public class ConsoleNotifier implements OrderListener {
    @Override public void onStatusChanged(Order order) {
        if (order.getStatus() == com.group3.fooddelivery.domain.OrderStatus.PLACED)
            System.out.println("  [notify " + order.getRestaurant().getName() + "] new order #" + order.getId());
        System.out.println("  [notify " + order.getCustomer().getName() + "] order #"
                + order.getId() + " is " + order.getStatus());
    }
    @Override public void onRiderAssigned(Order order) {
        System.out.println("  [notify " + order.getRider().getName() + "] you have order #" + order.getId());
    }
}
