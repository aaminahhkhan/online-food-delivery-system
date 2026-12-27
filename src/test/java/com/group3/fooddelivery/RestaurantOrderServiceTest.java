package com.group3.fooddelivery;

import static org.junit.Assert.*;

import com.group3.fooddelivery.domain.*;
import com.group3.fooddelivery.notify.OrderListener;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

public class RestaurantOrderServiceTest {
    final TestData d = new TestData();

    @Test public void ut10_acceptAssignsFreeRider() {
        Order order = d.order(1, PaymentMethod.ONLINE);
        d.kitchen.accept(order.getId());
        assertEquals(OrderStatus.ACCEPTED, order.getStatus());
        assertSame(d.rider, order.getRider());
        assertFalse(d.rider.isAvailable());
    }
    @Test public void ut11_rejectRefundsOnlinePayment() {
        Order order = d.order(1, PaymentMethod.ONLINE);
        d.kitchen.reject(order.getId());
        assertEquals(OrderStatus.REJECTED, order.getStatus());
        assertEquals(PaymentStatus.REFUNDED, order.getPayment().getStatus());
    }
    @Test public void ut12_failedRefundIsMarkedPending() {
        Order order = d.order(1, PaymentMethod.ONLINE);
        d.gateway.refundWorks = false;
        d.kitchen.reject(order.getId());
        assertEquals(PaymentStatus.REFUND_PENDING, order.getPayment().getStatus());
    }
    @Test public void ut13_orderExpiresAtTenMinutesNotBefore() {
        Order order = d.order(1, PaymentMethod.ONLINE);
        d.clock.forward(Duration.ofMinutes(9));
        assertEquals(0, d.kitchen.cancelExpired());
        d.clock.forward(Duration.ofMinutes(1));
        assertEquals(1, d.kitchen.cancelExpired());
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }
    @Test public void ut14_riderNeverGetsTwoOrders() {
        Order first = d.order(1, PaymentMethod.ONLINE);
        Order second = d.order(1, PaymentMethod.ONLINE);
        d.kitchen.accept(first.getId());
        d.kitchen.accept(second.getId());
        assertNull(second.getRider());
    }
    @Test public void ut15_declinedOrderGoesToAnotherRider() {
        Rider backup = new Rider("Hamza");
        d.assigner.register(backup);
        Order order = d.order(1, PaymentMethod.ONLINE);
        d.kitchen.accept(order.getId());
        d.assigner.decline(order);
        assertSame(backup, order.getRider());
        assertTrue(d.rider.isAvailable());
    }
    @Test public void ut16_orderCannotBeAcceptedTwice() {
        Order order = d.order(1, PaymentMethod.ONLINE);
        d.kitchen.accept(order.getId());
        assertThrows(OrderException.class, () -> d.kitchen.accept(order.getId()));
    }
    @Test public void ut17_waitingOrderGetsRiderAfterDelivery() {
        Order first = d.order(1, PaymentMethod.ONLINE);
        Order second = d.order(1, PaymentMethod.ONLINE);
        d.kitchen.accept(first.getId());
        d.kitchen.accept(second.getId());
        assertNull(second.getRider());
        d.kitchen.updateStatus(first.getId(), OrderStatus.READY);
        d.kitchen.updateStatus(first.getId(), OrderStatus.PICKED_UP);
        d.kitchen.updateStatus(first.getId(), OrderStatus.DELIVERED);
        assertEquals(OrderStatus.DELIVERED, first.getStatus());
        assertSame(d.rider, second.getRider());
    }
    @Test public void ut18_eachAssignedRiderIsNotified() {
        Rider backup = new Rider("Hamza");
        d.assigner.register(backup);
        List<String> told = new ArrayList<>();
        d.events.subscribe(new OrderListener() {
            @Override public void onStatusChanged(Order order) { }
            @Override public void onRiderAssigned(Order order) { told.add(order.getRider().getName()); }
        });
        Order order = d.order(1, PaymentMethod.ONLINE);
        d.kitchen.accept(order.getId());
        d.kitchen.decline(order.getId());
        assertEquals(List.of("Bilal", "Hamza"), told);
    }
}
