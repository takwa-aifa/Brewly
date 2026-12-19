package com.brewly.app.data.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Map;

public class StarterMenuTest {

    @Test
    public void hasFourCategoriesAndTwelveProducts() {
        assertEquals(4, StarterMenu.categories().size());
        assertEquals(12, StarterMenu.products().size());
    }

    @Test
    public void everyProductHasAPriceAndAnExistingCategory() {
        for (Map<String, Object> product : StarterMenu.products().values()) {
            assertTrue((long) product.get("basePriceMillimes") > 0);
            assertTrue(StarterMenu.categories().containsKey((String) product.get("categoryId")));
        }
    }
}
