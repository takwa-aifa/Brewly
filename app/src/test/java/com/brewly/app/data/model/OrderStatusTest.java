package com.brewly.app.data.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class OrderStatusTest {

    @Test
    public void readsTheSavedName() {
        for (OrderStatus status : OrderStatus.values()) {
            assertEquals(status, OrderStatus.fromName(status.name()));
        }
    }

    @Test
    public void unknownNameDoesNotCrash() {
        assertEquals(OrderStatus.PENDING, OrderStatus.fromName("ready"));
        assertEquals(OrderStatus.PENDING, OrderStatus.fromName(null));
    }

    @Test
    public void onlyPendingOrdersCanBeCancelled() {
        for (OrderStatus status : OrderStatus.values()) {
            assertEquals(status == OrderStatus.PENDING, status.canBeCancelled());
        }
    }

    @Test
    public void staffMoveAnOrderOneStepAtATime() {
        assertEquals(OrderStatus.PREPARING, OrderStatus.PENDING.next());
        assertEquals(OrderStatus.READY, OrderStatus.PREPARING.next());
        assertEquals(OrderStatus.COMPLETED, OrderStatus.READY.next());
        assertNull(OrderStatus.COMPLETED.next());
        assertNull(OrderStatus.CANCELLED.next());
    }

    @Test
    public void finishedOrdersAreNotActive() {
        assertTrue(OrderStatus.READY.isActive());
        assertFalse(OrderStatus.COMPLETED.isActive());
        assertFalse(OrderStatus.CANCELLED.isActive());
    }
}
