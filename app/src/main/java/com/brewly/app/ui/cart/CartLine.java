package com.brewly.app.ui.cart;

import com.brewly.app.data.model.CartItem;
import com.brewly.app.util.OptionsFormatter;
import com.brewly.app.util.PriceCalculator;

/** One row of the cart, with the price of today's menu. */
public class CartLine {

    public final CartItem item;
    public final boolean available;
    public final long unitPrice;

    CartLine(CartItem item, boolean available, long unitPrice) {
        this.item = item;
        this.available = available;
        this.unitPrice = unitPrice;
    }

    public long getTotal() {
        return PriceCalculator.lineTotal(unitPrice, item.getQuantity());
    }

    public String getOptions() {
        return OptionsFormatter.format(item.getSizeName(), item.getExtraNames());
    }
}
