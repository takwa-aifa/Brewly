package com.brewly.app.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

/** The whole menu, loaded once and shared by Home, Menu and Product details. */
public class CoffeeMenu {

    private final List<Category> categories;
    private final List<Product> products;

    public CoffeeMenu(@NonNull List<Category> categories, @NonNull List<Product> products) {
        this.categories = categories;
        this.products = products;
    }

    @NonNull
    public List<Category> getCategories() {
        return categories;
    }

    @NonNull
    public List<Product> getProducts() {
        return products;
    }

    public boolean isEmpty() {
        return products.isEmpty();
    }

    @Nullable
    public Product findProduct(@Nullable String id) {
        for (Product product : products) {
            if (product.getId().equals(id)) {
                return product;
            }
        }
        return null;
    }
}
