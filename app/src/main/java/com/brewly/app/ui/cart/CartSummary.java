package com.brewly.app.ui.cart;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.brewly.app.data.model.CartItem;
import com.brewly.app.data.model.CoffeeMenu;
import com.brewly.app.data.model.Product;
import com.brewly.app.util.PriceCalculator;

import java.util.ArrayList;
import java.util.List;

/** The cart combined with the current menu. */
public class CartSummary {

    public final List<CartLine> lines;
    public final long total;
    public final int itemCount;
    /** False when the cart is empty, an item is sold out, or the menu is not loaded yet. */
    public final boolean canOrder;

    private CartSummary(List<CartLine> lines, long total, int itemCount, boolean canOrder) {
        this.lines = lines;
        this.total = total;
        this.itemCount = itemCount;
        this.canOrder = canOrder;
    }

    /** Sold-out items stay visible, but they are not part of the total. */
    @NonNull
    public static CartSummary create(@NonNull List<CartItem> items, @Nullable CoffeeMenu menu) {
        List<CartLine> lines = new ArrayList<>();
        long total = 0;
        int count = 0;
        boolean allAvailable = true;
        for (CartItem item : items) {
            CartLine line = createLine(item, menu);
            lines.add(line);
            count += item.getQuantity();
            if (line.available) {
                total += line.getTotal();
            } else {
                allAvailable = false;
            }
        }
        return new CartSummary(lines, total, count,
                menu != null && allAvailable && !lines.isEmpty());
    }

    private static CartLine createLine(CartItem item, @Nullable CoffeeMenu menu) {
        if (menu == null) {
            return new CartLine(item, true, item.getUnitPriceMillimes());
        }
        Product product = menu.findProduct(item.getProductId());
        if (product == null) {
            return new CartLine(item, false, item.getUnitPriceMillimes());
        }
        return new CartLine(item, product.isAvailable(),
                PriceCalculator.unitPrice(product, item.getSizeId(), item.getExtraIds()));
    }

    @NonNull
    public List<CartItem> getItems() {
        List<CartItem> items = new ArrayList<>();
        for (CartLine line : lines) {
            items.add(line.item);
        }
        return items;
    }
}
