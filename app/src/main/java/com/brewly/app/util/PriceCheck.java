package com.brewly.app.util;

import androidx.annotation.NonNull;

import com.brewly.app.data.model.CoffeeMenu;
import com.brewly.app.data.model.Order;
import com.brewly.app.data.model.OrderItem;
import com.brewly.app.data.model.Product;
import com.brewly.app.data.model.ProductExtra;
import com.brewly.app.data.model.ProductSize;

import java.util.HashSet;

/**
 * Compares an order with the current menu. The total comes from the phone of the customer, and
 * the security rules cannot recalculate it, so staff get a warning when it looks wrong.
 * The warning also appears when the menu has changed after the order.
 */
public final class PriceCheck {

    private PriceCheck() {
    }

    public static boolean matchesMenu(@NonNull Order order, @NonNull CoffeeMenu menu) {
        long total = 0;
        for (OrderItem item : order.getItems()) {
            Product product = menu.findProduct(item.getProductId());
            if (product == null || item.getQuantity() < 1 || !namesMatch(item, product)) {
                return false;
            }
            long unitPrice = PriceCalculator.unitPrice(
                    product, item.getSizeId(), item.getExtraIds());
            long lineTotal = PriceCalculator.lineTotal(unitPrice, item.getQuantity());
            if (item.getLineTotalMillimes() != lineTotal) {
                return false;
            }
            total += lineTotal;
        }
        return total == order.getTotalMillimes();
    }

    /** The barista reads the names, but the price comes from the ids: both must agree. */
    private static boolean namesMatch(OrderItem item, Product product) {
        if (!product.getName().equals(item.getName())
                || !sizeName(product, item.getSizeId()).equals(item.getSizeName())
                || item.getExtraIds().size() != item.getExtraNames().size()
                || new HashSet<>(item.getExtraIds()).size() != item.getExtraIds().size()) {
            return false;
        }
        for (int i = 0; i < item.getExtraIds().size(); i++) {
            String name = extraName(product, item.getExtraIds().get(i));
            if (name.isEmpty() || !name.equals(item.getExtraNames().get(i))) {
                return false;
            }
        }
        return true;
    }

    private static String sizeName(Product product, String sizeId) {
        for (ProductSize size : product.getSizes()) {
            if (size.getId().equals(sizeId)) {
                return size.getName();
            }
        }
        // Only a product without sizes may have an empty size name
        return product.getSizes().isEmpty() ? "" : "unknown size";
    }

    private static String extraName(Product product, String extraId) {
        for (ProductExtra extra : product.getExtras()) {
            if (extra.getId().equals(extraId)) {
                return extra.getName();
            }
        }
        return "";
    }
}
