package com.group3.fooddelivery.notify;

import com.group3.fooddelivery.domain.Order;

/** Observer pattern: told whenever an order changes. */
public interface OrderListener {
    void onStatusChanged(Order order);
}
