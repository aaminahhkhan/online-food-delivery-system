package com.group3.fooddelivery.service;

import com.group3.fooddelivery.domain.*;
import java.util.*;

/** Gives an accepted order to a free rider (BR-07). */
public class RiderAssigner {
    private final List<Rider> riders = new ArrayList<>();
    private final Map<Order, Set<Rider>> declined = new HashMap<>();

    public void register(Rider rider) { riders.add(rider); }

    /** Returns empty if no rider is free; call again later. */
    public Optional<Rider> assign(Order order) {
        if (order.getStatus() != OrderStatus.ACCEPTED && order.getStatus() != OrderStatus.READY)
            throw new OrderException("Order is not waiting for a rider");
        if (order.getRider() != null) return Optional.of(order.getRider());
        Set<Rider> refused = declined.getOrDefault(order, Set.of());
        Optional<Rider> free = riders.stream()
                .filter(r -> r.isAvailable() && !refused.contains(r))
                .findFirst();
        free.ifPresent(r -> { r.take(order); order.setRider(r); });
        return free;
    }

    public Optional<Rider> decline(Order order) {
        Rider rider = order.getRider();
        if (rider == null) throw new OrderException("Order has no rider");
        if (order.getStatus() == OrderStatus.PICKED_UP || order.getStatus() == OrderStatus.DELIVERED)
            throw new OrderException("Food is already picked up");
        declined.computeIfAbsent(order, o -> new HashSet<>()).add(rider);
        rider.release();
        order.setRider(null);
        return assign(order);
    }
}
