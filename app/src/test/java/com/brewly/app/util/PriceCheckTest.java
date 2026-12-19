package com.brewly.app.util;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.brewly.app.data.model.CoffeeMenu;
import com.brewly.app.data.model.Order;
import com.brewly.app.data.model.OrderItem;
import com.brewly.app.data.model.Product;
import com.brewly.app.data.model.ProductExtra;
import com.brewly.app.data.model.ProductSize;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class PriceCheckTest {

    private Product latte;
    private CoffeeMenu menu;
    private OrderItem item;
    private Order order;

    /** 2 large lattes with vanilla: 2 x (6000 + 2000 + 1000) = 18000. */
    @Before
    public void createOrder() {
        latte = new Product();
        latte.setId("latte");
        latte.setName("Latte");
        latte.setBasePriceMillimes(6000);
        latte.setSizes(Arrays.asList(size("small", "Small", 0), size("large", "Large", 2000)));
        ProductExtra vanilla = new ProductExtra();
        vanilla.setId("vanilla");
        vanilla.setName("Vanilla syrup");
        vanilla.setPriceMillimes(1000);
        latte.setExtras(Collections.singletonList(vanilla));
        menu = new CoffeeMenu(Collections.emptyList(), Collections.singletonList(latte));

        item = new OrderItem();
        item.setProductId("latte");
        item.setName("Latte");
        item.setSizeId("large");
        item.setSizeName("Large");
        item.setExtraIds(Collections.singletonList("vanilla"));
        item.setExtraNames(Collections.singletonList("Vanilla syrup"));
        item.setQuantity(2);
        item.setLineTotalMillimes(18000);
        order = new Order();
        order.setItems(Collections.singletonList(item));
        order.setTotalMillimes(18000);
    }

    @Test
    public void correctOrderMatches() {
        assertTrue(PriceCheck.matchesMenu(order, menu));
    }

    @Test
    public void wrongTotalIsFound() {
        order.setTotalMillimes(1);
        assertFalse(PriceCheck.matchesMenu(order, menu));
    }

    @Test
    public void wrongLineTotalIsFound() {
        item.setLineTotalMillimes(1800);
        assertFalse(PriceCheck.matchesMenu(order, menu));
    }

    @Test
    public void newMenuPriceIsFound() {
        latte.setBasePriceMillimes(6500);
        assertFalse(PriceCheck.matchesMenu(order, menu));
    }

    @Test
    public void productThatLeftTheMenuIsFound() {
        item.setProductId("old_drink");
        assertFalse(PriceCheck.matchesMenu(order, menu));
    }

    @Test
    public void largeDrinkAtTheSmallPriceIsFound() {
        item.setSizeId("small");
        item.setLineTotalMillimes(14000);
        order.setTotalMillimes(14000);
        assertFalse(PriceCheck.matchesMenu(order, menu));
    }

    @Test
    public void unpaidExtraIsFound() {
        item.setExtraIds(Collections.emptyList());
        item.setLineTotalMillimes(16000);
        order.setTotalMillimes(16000);
        assertFalse(PriceCheck.matchesMenu(order, menu));
    }

    @Test
    public void negativeQuantityIsFound() {
        item.setQuantity(-2);
        item.setLineTotalMillimes(-18000);
        order.setTotalMillimes(-18000);
        assertFalse(PriceCheck.matchesMenu(order, menu));
    }

    private static ProductSize size(String id, String name, long delta) {
        ProductSize size = new ProductSize();
        size.setId(id);
        size.setName(name);
        size.setPriceDeltaMillimes(delta);
        return size;
    }
}
