package com.group3.fooddelivery;

import static org.junit.Assert.*;

import com.group3.fooddelivery.domain.*;
import java.time.Duration;
import org.junit.Test;

public class CartTest {
    final TestData d = new TestData();

    @Test public void ut01_addsItemsAndCalculatesSubtotal() {
        d.customer.getCart().add(d.restaurant, d.meal, 2);
        assertEquals(600, d.customer.getCart().subtotal());
    }
    @Test public void ut02_quantityTwentyIsAllowed() {
        d.customer.getCart().add(d.restaurant, d.meal, 20);
        assertEquals(20, d.customer.getCart().getItems().get(0).quantity());
    }
    @Test public void ut03_quantityOutsideRangeIsRefused() {
        Cart cart = d.customer.getCart();
        assertThrows(OrderException.class, () -> cart.add(d.restaurant, d.meal, 0));
        assertThrows(OrderException.class, () -> cart.add(d.restaurant, d.meal, 21));
        assertTrue(cart.isEmpty());
    }
    @Test public void ut04_secondRestaurantIsRefused() {
        d.customer.getCart().add(d.restaurant, d.meal, 1);
        Restaurant other = new Restaurant("Other");
        MenuItem item = new MenuItem("Pizza", 900);
        other.addItem(item);
        assertThrows(OrderException.class, () -> d.customer.getCart().add(other, item, 1));
    }
}
