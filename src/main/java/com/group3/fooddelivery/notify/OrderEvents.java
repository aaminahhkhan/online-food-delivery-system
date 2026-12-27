package com.group3.fooddelivery.notify;

import com.group3.fooddelivery.domain.Order;
import java.util.ArrayList;
import java.util.List;

public class OrderEvents {
    private final List<OrderListener> listeners = new ArrayList<>();

    public void subscribe(OrderListener listener) { listeners.add(listener); }
    public void publish(Order order) { listeners.forEach(l -> l.onStatusChanged(order)); }
    public void publishAssignment(Order order) { listeners.forEach(l -> l.onRiderAssigned(order)); }
}
