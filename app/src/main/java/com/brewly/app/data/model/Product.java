package com.brewly.app.data.model;

import java.util.ArrayList;
import java.util.List;

/** A document of the "products" collection. The id is the document id. */
public class Product {

    private String id = "";
    private String name = "";
    private String description = "";
    private String categoryId = "";
    private String imageKey = "";
    private long basePriceMillimes;
    private List<ProductSize> sizes = new ArrayList<>();
    private List<ProductExtra> extras = new ArrayList<>();
    private boolean available;
    private boolean featured;
    private int sortOrder;

    /** Firestore needs an empty constructor. */
    public Product() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getImageKey() {
        return imageKey;
    }

    public void setImageKey(String imageKey) {
        this.imageKey = imageKey;
    }

    public long getBasePriceMillimes() {
        return basePriceMillimes;
    }

    public void setBasePriceMillimes(long basePriceMillimes) {
        this.basePriceMillimes = basePriceMillimes;
    }

    public List<ProductSize> getSizes() {
        return sizes;
    }

    public void setSizes(List<ProductSize> sizes) {
        this.sizes = sizes;
    }

    public List<ProductExtra> getExtras() {
        return extras;
    }

    public void setExtras(List<ProductExtra> extras) {
        this.extras = extras;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }
}
