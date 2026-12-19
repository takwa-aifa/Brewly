package com.brewly.app.util;

import static org.junit.Assert.assertEquals;

import com.brewly.app.data.model.Product;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class MenuFilterTest {

    private final List<Product> products = Arrays.asList(
            product("Latte", "Espresso and milk", "hot"),
            product("Iced latte", "Espresso and cold milk", "iced"),
            product("Croissant", "Buttery layers", "pastry"));

    @Test
    public void showsEverythingByDefault() {
        assertEquals(3, MenuFilter.filter(products, MenuFilter.ALL, "").size());
    }

    @Test
    public void filtersByCategory() {
        List<Product> result = MenuFilter.filter(products, "pastry", "");
        assertEquals(1, result.size());
        assertEquals("Croissant", result.get(0).getName());
    }

    @Test
    public void searchIgnoresCapitalsAndSpaces() {
        assertEquals(2, MenuFilter.filter(products, MenuFilter.ALL, "  LATTE ").size());
    }

    @Test
    public void searchAlsoReadsTheDescription() {
        assertEquals(1, MenuFilter.filter(products, MenuFilter.ALL, "buttery").size());
    }

    @Test
    public void categoryAndSearchWorkTogether() {
        assertEquals(1, MenuFilter.filter(products, "iced", "latte").size());
        assertEquals(0, MenuFilter.filter(products, "pastry", "latte").size());
    }

    private static Product product(String name, String description, String categoryId) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setCategoryId(categoryId);
        return product;
    }
}
