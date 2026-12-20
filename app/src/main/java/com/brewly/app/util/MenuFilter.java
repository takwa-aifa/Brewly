package com.brewly.app.util;

import com.brewly.app.data.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Chooses the products to show on the Menu screen. */
public final class MenuFilter {

    /** The category id that means "show everything". */
    public static final String ALL = "";
    /** The category id that means "show my favourites". No real category has a star in its id. */
    public static final String FAVORITES = "*favorites";

    private MenuFilter() {
    }

    public static List<Product> filter(List<Product> products, String categoryId, String search,
                                       Set<String> favoriteIds) {
        String words = search.trim().toLowerCase(Locale.ROOT);
        List<Product> result = new ArrayList<>();
        for (Product product : products) {
            if (isInCategory(product, categoryId, favoriteIds) && matches(product, words)) {
                result.add(product);
            }
        }
        return result;
    }

    private static boolean isInCategory(Product product, String categoryId,
                                        Set<String> favoriteIds) {
        if (FAVORITES.equals(categoryId)) {
            return favoriteIds.contains(product.getId());
        }
        return ALL.equals(categoryId) || categoryId.equals(product.getCategoryId());
    }

    private static boolean matches(Product product, String words) {
        return product.getName().toLowerCase(Locale.ROOT).contains(words)
                || product.getDescription().toLowerCase(Locale.ROOT).contains(words);
    }
}
