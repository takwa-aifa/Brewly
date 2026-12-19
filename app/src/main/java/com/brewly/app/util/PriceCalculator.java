package com.brewly.app.util;

import com.brewly.app.data.model.Product;
import com.brewly.app.data.model.ProductExtra;
import com.brewly.app.data.model.ProductSize;

import java.util.Collection;

/** The only place where Brewly calculates a price. All amounts are in millimes. */
public final class PriceCalculator {

    private PriceCalculator() {
    }

    /** Price of one item. Ids that the product does not offer add nothing. */
    public static long unitPrice(Product product, String sizeId, Collection<String> extraIds) {
        long price = product.getBasePriceMillimes();
        for (ProductSize size : product.getSizes()) {
            if (size.getId().equals(sizeId)) {
                price += size.getPriceDeltaMillimes();
            }
        }
        for (ProductExtra extra : product.getExtras()) {
            if (extraIds.contains(extra.getId())) {
                price += extra.getPriceMillimes();
            }
        }
        return price;
    }

    public static long lineTotal(long unitPrice, int quantity) {
        return unitPrice * quantity;
    }
}
