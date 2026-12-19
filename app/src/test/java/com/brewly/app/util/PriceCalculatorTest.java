package com.brewly.app.util;

import static org.junit.Assert.assertEquals;

import com.brewly.app.data.model.Product;
import com.brewly.app.data.model.ProductExtra;
import com.brewly.app.data.model.ProductSize;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class PriceCalculatorTest {

    private Product latte;

    @Before
    public void createLatte() {
        latte = new Product();
        latte.setBasePriceMillimes(6000);
        latte.setSizes(Arrays.asList(size("small", 0), size("large", 2000)));
        latte.setExtras(Arrays.asList(extra("vanilla", 1000), extra("oat_milk", 2000)));
    }

    @Test
    public void smallSizeCostsTheBasePrice() {
        assertEquals(6000L, PriceCalculator.unitPrice(latte, "small", Collections.emptySet()));
    }

    @Test
    public void sizeAndExtrasAreAdded() {
        assertEquals(11000L, PriceCalculator.unitPrice(latte, "large",
                Arrays.asList("vanilla", "oat_milk")));
    }

    @Test
    public void unknownChoicesAddNothing() {
        assertEquals(6000L, PriceCalculator.unitPrice(latte, "giant",
                Collections.singleton("gold")));
    }

    @Test
    public void quantityMultipliesThePrice() {
        assertEquals(24000L, PriceCalculator.lineTotal(8000, 3));
    }

    private static ProductSize size(String id, long delta) {
        ProductSize size = new ProductSize();
        size.setId(id);
        size.setPriceDeltaMillimes(delta);
        return size;
    }

    private static ProductExtra extra(String id, long price) {
        ProductExtra extra = new ProductExtra();
        extra.setId(id);
        extra.setPriceMillimes(price);
        return extra;
    }
}
