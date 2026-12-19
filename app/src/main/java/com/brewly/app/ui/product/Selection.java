package com.brewly.app.ui.product;

import androidx.annotation.NonNull;

import com.brewly.app.data.model.Product;
import com.brewly.app.util.PriceCalculator;

import java.util.Set;

/** What the customer has chosen on the Product details screen. */
public class Selection {

    public final Product product;
    /** Empty when the product has only one size. */
    public final String sizeId;
    public final Set<String> extraIds;
    public final int quantity;

    Selection(@NonNull Product product, @NonNull String sizeId, @NonNull Set<String> extraIds,
              int quantity) {
        this.product = product;
        this.sizeId = sizeId;
        this.extraIds = extraIds;
        this.quantity = quantity;
    }

    public long getUnitPrice() {
        return PriceCalculator.unitPrice(product, sizeId, extraIds);
    }

    public long getTotal() {
        return PriceCalculator.lineTotal(getUnitPrice(), quantity);
    }
}
