package com.brewly.app.data.repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The first menu of the shop. Staff add it once, then edit it in the Firebase console. */
final class StarterMenu {

    private static final List<Map<String, Object>> NONE = Collections.emptyList();

    private static final List<Map<String, Object>> DRINK_SIZES = Arrays.asList(
            option("small", "Small", "priceDeltaMillimes", 0),
            option("medium", "Medium", "priceDeltaMillimes", 1000),
            option("large", "Large", "priceDeltaMillimes", 2000));

    private static final List<Map<String, Object>> ESPRESSO_SIZES = Arrays.asList(
            option("single", "Single", "priceDeltaMillimes", 0),
            option("double", "Double", "priceDeltaMillimes", 1500));

    private static final List<Map<String, Object>> COFFEE_EXTRAS = Arrays.asList(
            option("extra_shot", "Extra shot", "priceMillimes", 1500),
            option("vanilla", "Vanilla syrup", "priceMillimes", 1000),
            option("caramel", "Caramel syrup", "priceMillimes", 1000),
            option("oat_milk", "Oat milk", "priceMillimes", 2000));

    private StarterMenu() {
    }

    /** Document id to document content. */
    static Map<String, Map<String, Object>> categories() {
        Map<String, Map<String, Object>> documents = new LinkedHashMap<>();
        addCategory(documents, "hot", "Hot coffee");
        addCategory(documents, "iced", "Iced drinks");
        addCategory(documents, "tea", "Tea and more");
        addCategory(documents, "pastry", "Pastries");
        return documents;
    }

    /** Document id to document content. Prices are in millimes: 5500 means 5.500 TND. */
    static Map<String, Map<String, Object>> products() {
        Map<String, Map<String, Object>> documents = new LinkedHashMap<>();
        addProduct(documents, "espresso", "Espresso", "hot", 3500, false,
                "A short, intense shot with a golden crema.",
                ESPRESSO_SIZES, NONE);
        addProduct(documents, "cappuccino", "Cappuccino", "hot", 5500, true,
                "Espresso with steamed milk and a thick layer of foam.",
                DRINK_SIZES, COFFEE_EXTRAS);
        addProduct(documents, "latte", "Latte", "hot", 6000, false,
                "Smooth espresso with plenty of steamed milk.",
                DRINK_SIZES, COFFEE_EXTRAS);
        addProduct(documents, "mocha", "Mocha", "hot", 7000, true,
                "Espresso, steamed milk and dark chocolate.",
                DRINK_SIZES, COFFEE_EXTRAS);
        addProduct(documents, "iced_latte", "Iced latte", "iced", 7500, true,
                "Espresso and cold milk over ice.",
                DRINK_SIZES, COFFEE_EXTRAS);
        addProduct(documents, "cold_brew", "Cold brew", "iced", 8000, false,
                "Coffee steeped slowly in cold water for a mellow taste.",
                DRINK_SIZES, COFFEE_EXTRAS);
        addProduct(documents, "iced_mocha", "Iced mocha", "iced", 8500, false,
                "Chocolate, espresso and cold milk over ice.",
                DRINK_SIZES, COFFEE_EXTRAS);
        addProduct(documents, "mint_tea", "Mint tea", "tea", 3000, false,
                "Green tea with fresh mint leaves.",
                DRINK_SIZES, NONE);
        addProduct(documents, "hot_chocolate", "Hot chocolate", "tea", 6500, false,
                "Rich melted chocolate with steamed milk.",
                DRINK_SIZES, NONE);
        addProduct(documents, "croissant", "Croissant", "pastry", 3000, true,
                "Crisp, buttery layers, baked each morning.",
                NONE, NONE);
        addProduct(documents, "muffin", "Chocolate muffin", "pastry", 4000, false,
                "Soft muffin with chocolate chips.",
                NONE, NONE);
        addProduct(documents, "cheesecake", "Cheesecake", "pastry", 8500, false,
                "Creamy cheesecake on a biscuit base.",
                NONE, NONE);
        return documents;
    }

    private static void addCategory(Map<String, Map<String, Object>> documents,
                                    String id, String name) {
        Map<String, Object> category = new HashMap<>();
        category.put("name", name);
        category.put("iconKey", id);
        category.put("sortOrder", documents.size() + 1);
        category.put("active", true);
        documents.put(id, category);
    }

    private static void addProduct(Map<String, Map<String, Object>> documents,
                                   String id, String name, String categoryId, long price,
                                   boolean featured, String description,
                                   List<Map<String, Object>> sizes,
                                   List<Map<String, Object>> extras) {
        Map<String, Object> product = new HashMap<>();
        product.put("name", name);
        product.put("description", description);
        product.put("categoryId", categoryId);
        product.put("basePriceMillimes", price);
        product.put("imageKey", id);
        product.put("sizes", new ArrayList<>(sizes));
        product.put("extras", new ArrayList<>(extras));
        product.put("available", true);
        product.put("featured", featured);
        product.put("sortOrder", documents.size() + 1);
        documents.put(id, product);
    }

    private static Map<String, Object> option(String id, String name, String priceField,
                                              long price) {
        Map<String, Object> option = new HashMap<>();
        option.put("id", id);
        option.put("name", name);
        option.put(priceField, price);
        return option;
    }
}
