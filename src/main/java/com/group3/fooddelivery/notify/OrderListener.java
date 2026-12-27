package com.group3.fooddelivery.notify;

import com.group3.fooddelivery.domain.Order;

/** Observer pattern: told whenever an order changes. */
public interface OrderListener {
    void onStatusChanged(Order order);
    /** Told when a rider is given an order (UC-04 step 3). */
    default void onRiderAssigned(Order order) { }
}
