package com.brewly.app.data.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.TreeSet;

/** A document of users/{uid}/cart. The id is the document id. */
public class CartItem {

    private String id = "";
    private String productId = "";
    private String name = "";
    private String imageKey = "";
    private String categoryId = "";
    private String sizeId = "";
    private String sizeName = "";
    private List<String> extraIds = new ArrayList<>();
    private List<String> extraNames = new ArrayList<>();
    private long unitPriceMillimes;
    private int quantity;

    /** Firestore needs an empty constructor. */
    public CartItem() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImageKey() {
        return imageKey;
    }

    public void setImageKey(String imageKey) {
        this.imageKey = imageKey;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getSizeId() {
        return sizeId;
    }

    public void setSizeId(String sizeId) {
        this.sizeId = sizeId;
    }

    public String getSizeName() {
        return sizeName;
    }

    public void setSizeName(String sizeName) {
        this.sizeName = sizeName;
    }

    public List<String> getExtraIds() {
        return extraIds;
    }

    public void setExtraIds(List<String> extraIds) {
        this.extraIds = extraIds;
    }

    public List<String> getExtraNames() {
        return extraNames;
    }

    public void setExtraNames(List<String> extraNames) {
        this.extraNames = extraNames;
    }

    public long getUnitPriceMillimes() {
        return unitPriceMillimes;
    }

    public void setUnitPriceMillimes(long unitPriceMillimes) {
        this.unitPriceMillimes = unitPriceMillimes;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /** The same product, size and extras always give the same id, whatever order they are in. */
    public static String createId(String productId, String sizeId, Collection<String> extraIds) {
        StringBuilder id = new StringBuilder(productId).append('-').append(sizeId);
        for (String extraId : new TreeSet<>(extraIds)) {
            id.append('-').append(extraId);
        }
        return id.toString();
    }
}
