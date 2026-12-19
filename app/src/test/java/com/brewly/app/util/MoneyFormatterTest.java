package com.brewly.app.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MoneyFormatterTest {

    @Test
    public void showsThreeDecimals() {
        assertEquals("6.500 TND", MoneyFormatter.format(6500));
        assertEquals("0.050 TND", MoneyFormatter.format(50));
        assertEquals("12.005 TND", MoneyFormatter.format(12005));
        assertEquals("0.000 TND", MoneyFormatter.format(0));
    }
}
