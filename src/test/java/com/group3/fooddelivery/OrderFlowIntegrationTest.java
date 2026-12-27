package com.group3.fooddelivery;

import static org.junit.Assert.*;

import com.group3.fooddelivery.domain.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

public class OrderFlowIntegrationTest {
    @Test public void it01_placeAcceptAndDeliver() {
        TestData d = new TestData();
        List<OrderStatus> seen = new ArrayList<>();
        d.events.subscribe(order -> seen.add(order.getStatus()));

        Order order = d.order(2, PaymentMethod.ONLINE);
        d.kitchen.accept(order.getId());
        order.moveTo(OrderStatus.READY);
        order.moveTo(OrderStatus.PICKED_UP);
        order.moveTo(OrderStatus.DELIVERED);
        d.rider.release();

        assertEquals(List.of(OrderStatus.PLACED, OrderStatus.ACCEPTED), seen);
        assertEquals(700, order.total());
        assertEquals(PaymentStatus.PAID, order.getPayment().getStatus());
        assertTrue(d.rider.isAvailable());
    }
}
