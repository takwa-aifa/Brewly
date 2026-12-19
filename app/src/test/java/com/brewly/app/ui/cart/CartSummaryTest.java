package com.brewly.app.ui.cart;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.brewly.app.data.model.CartItem;
import com.brewly.app.data.model.CoffeeMenu;
import com.brewly.app.data.model.Product;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class CartSummaryTest {

    private final Product latte = product("latte", 6000, true);
    private final Product muffin = product("muffin", 4000, true);
    private final CoffeeMenu menu =
            new CoffeeMenu(Collections.emptyList(), Arrays.asList(latte, muffin));

    @Test
    public void addsUpLinesAndQuantities() {
        CartSummary cart = CartSummary.create(
                Arrays.asList(item("latte", 2), item("muffin", 1)), menu);
        assertEquals(16000L, cart.total);
        assertEquals(3, cart.itemCount);
        assertTrue(cart.canOrder);
    }

    @Test
    public void usesTheMenuPriceNotTheSavedPrice() {
        CartItem item = item("latte", 1);
        item.setUnitPriceMillimes(1);
        assertEquals(6000L, CartSummary.create(Collections.singletonList(item), menu).total);
    }

    @Test
    public void soldOutItemBlocksTheOrder() {
        latte.setAvailable(false);
        CartSummary cart = CartSummary.create(
                Arrays.asList(item("latte", 1), item("muffin", 1)), menu);
        assertFalse(cart.canOrder);
        assertEquals(4000L, cart.total);
    }

    @Test
    public void productRemovedFromTheMenuBlocksTheOrder() {
        assertFalse(CartSummary.create(
                Collections.singletonList(item("old_drink", 1)), menu).canOrder);
    }

    @Test
    public void emptyCartOrMissingMenuCannotBeOrdered() {
        assertFalse(CartSummary.create(Collections.emptyList(), menu).canOrder);
        assertFalse(CartSummary.create(
                Collections.singletonList(item("latte", 1)), null).canOrder);
    }

    @Test
    public void optionsAreReadable() {
        CartItem item = item("latte", 1);
        item.setSizeName("Medium");
        item.setExtraNames(Arrays.asList("Vanilla syrup", "Oat milk"));
        CartSummary cart = CartSummary.create(Collections.singletonList(item), menu);
        assertEquals("Medium, Vanilla syrup, Oat milk", cart.lines.get(0).getOptions());
    }

    private static Product product(String id, long price, boolean available) {
        Product product = new Product();
        product.setId(id);
        product.setBasePriceMillimes(price);
        product.setAvailable(available);
        return product;
    }

    private static CartItem item(String productId, int quantity) {
        CartItem item = new CartItem();
        item.setId(productId);
        item.setProductId(productId);
        item.setQuantity(quantity);
        return item;
    }
}
