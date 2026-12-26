package com.group3.fooddelivery;

import static org.junit.Assert.*;

import com.group3.fooddelivery.domain.*;
import java.time.Duration;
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
}
