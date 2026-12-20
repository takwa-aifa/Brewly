package com.brewly.app.util;

import static org.junit.Assert.assertEquals;

import com.brewly.app.data.model.Product;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class MenuFilterTest {

    private static final Set<String> NONE = Collections.emptySet();

    private final List<Product> products = Arrays.asList(
            product("Latte", "Espresso and milk", "hot"),
            product("Iced latte", "Espresso and cold milk", "iced"),
            product("Croissant", "Buttery layers", "pastry"));

    @Test
    public void showsEverythingByDefault() {
        assertEquals(3, MenuFilter.filter(products, MenuFilter.ALL, "", NONE).size());
    }

    @Test
    public void filtersByCategory() {
        List<Product> result = MenuFilter.filter(products, "pastry", "", NONE);
        assertEquals(1, result.size());
        assertEquals("Croissant", result.get(0).getName());
    }

    @Test
    public void searchIgnoresCapitalsAndSpaces() {
        assertEquals(2, MenuFilter.filter(products, MenuFilter.ALL, "  LATTE ", NONE).size());
    }

    @Test
    public void searchAlsoReadsTheDescription() {
        assertEquals(1, MenuFilter.filter(products, MenuFilter.ALL, "buttery", NONE).size());
    }

    @Test
    public void categoryAndSearchWorkTogether() {
        assertEquals(1, MenuFilter.filter(products, "iced", "latte", NONE).size());
        assertEquals(0, MenuFilter.filter(products, "pastry", "latte", NONE).size());
    }

    @Test
    public void favoritesShowOnlyTheChosenProducts() {
        Set<String> favorites = Collections.singleton("Latte");
        List<Product> result = MenuFilter.filter(products, MenuFilter.FAVORITES, "", favorites);
        assertEquals(1, result.size());
        assertEquals("Latte", result.get(0).getName());
        assertEquals(0, MenuFilter.filter(products, MenuFilter.FAVORITES, "", NONE).size());
    }

    private static Product product(String name, String description, String categoryId) {
        Product product = new Product();
        product.setId(name);
        product.setName(name);
        product.setDescription(description);
        product.setCategoryId(categoryId);
        return product;
    }
}
