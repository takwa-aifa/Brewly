package com.brewly.app.data.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class CartItemTest {

    @Test
    public void orderOfExtrasDoesNotMatter() {
        assertEquals(
                CartItem.createId("latte", "small", Arrays.asList("vanilla", "caramel")),
                CartItem.createId("latte", "small", Arrays.asList("caramel", "vanilla")));
    }

    @Test
    public void differentChoicesGiveDifferentItems() {
        String plain = CartItem.createId("latte", "small", Collections.emptyList());
        assertNotEquals(plain, CartItem.createId("latte", "large", Collections.emptyList()));
        assertNotEquals(plain,
                CartItem.createId("latte", "small", Collections.singletonList("vanilla")));
    }
}
