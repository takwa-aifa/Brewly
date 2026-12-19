package com.brewly.app.data.model;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class OrderTest {

    @Test
    public void numberIsShortAndInCapitals() {
        assertEquals("K7IAL", Order.createNumber("k7iaLcYkfqRE7HyugYHR"));
    }
}
