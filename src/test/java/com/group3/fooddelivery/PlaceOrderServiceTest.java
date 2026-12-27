package com.group3.fooddelivery;

import static org.junit.Assert.*;

import com.group3.fooddelivery.domain.*;
import java.time.Duration;
import org.junit.Test;

public class PlaceOrderServiceTest {
    final TestData d = new TestData();

    @Test public void ut05_exactMinimumOrderIsAccepted() {
        Order order = d.order(1, PaymentMethod.CASH_ON_DELIVERY);
        assertEquals(OrderStatus.PLACED, order.getStatus());
        assertEquals(400, order.total());
        assertTrue(d.customer.getCart().isEmpty());
    }
    @Test public void ut06_belowMinimumIsRefused() {
        d.customer.getCart().add(d.restaurant, d.snack, 1);
        assertThrows(OrderException.class,
                () -> d.ordering.placeOrder(d.customer, "Hostel 2", PaymentMethod.ONLINE));
        assertTrue(d.repository.all().isEmpty());
    }
    @Test public void ut07_blankAddressIsRefused() {
        d.customer.getCart().add(d.restaurant, d.meal, 1);
        assertThrows(OrderException.class,
                () -> d.ordering.placeOrder(d.customer, "  ", PaymentMethod.ONLINE));
    }
    @Test public void ut08_cashAboveLimitIsRefused() {
        assertThrows(OrderException.class, () -> d.order(17, PaymentMethod.CASH_ON_DELIVERY));
    }
    @Test public void ut09_failedPaymentCreatesNoOrderAndKeepsCart() {
        d.gateway.chargeWorks = false;
        assertThrows(OrderException.class, () -> d.order(1, PaymentMethod.ONLINE));
        assertTrue(d.repository.all().isEmpty());
        assertFalse(d.customer.getCart().isEmpty());
    }
    @Test public void ut19_orderTotalIsSumOfLineTotalsPlusDeliveryFee() {
        d.customer.getCart().add(d.restaurant, d.meal, 2);
        d.customer.getCart().add(d.restaurant, d.snack, 1);
        Order order = d.ordering.placeOrder(d.customer, "Hostel 2", PaymentMethod.ONLINE);
        int lineSum = order.getItems().stream().mapToInt(OrderItem::lineTotal).sum();
        assertEquals(899, lineSum);
        assertEquals(999, order.total());
    }
}
