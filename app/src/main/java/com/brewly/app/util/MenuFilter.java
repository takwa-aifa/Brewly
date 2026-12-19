package com.brewly.app.util;

import com.brewly.app.data.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Chooses the products to show on the Menu screen. */
public final class MenuFilter {

    /** The category id that means "show everything". */
    public static final String ALL = "";

    private MenuFilter() {
    }

    public static List<Product> filter(List<Product> products, String categoryId, String search) {
        String words = search.trim().toLowerCase(Locale.ROOT);
        List<Product> result = new ArrayList<>();
        for (Product product : products) {
            boolean rightCategory = ALL.equals(categoryId)
                    || categoryId.equals(product.getCategoryId());
            if (rightCategory && matches(product, words)) {
                result.add(product);
            }
        }
        return result;
    }

    private static boolean matches(Product product, String words) {
        return product.getName().toLowerCase(Locale.ROOT).contains(words)
                || product.getDescription().toLowerCase(Locale.ROOT).contains(words);
    }
}
