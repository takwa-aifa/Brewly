package com.brewly.app.data.model;

import java.util.ArrayList;
import java.util.List;

/** One line of an order: a copy of the product as it was when it was ordered. */
public class OrderItem {

    private String productId = "";
    private String name = "";
    private String sizeId = "";
    private String sizeName = "";
    private List<String> extraIds = new ArrayList<>();
    private List<String> extraNames = new ArrayList<>();
    private int quantity;
    private long unitPriceMillimes;
    private long lineTotalMillimes;

    /** Firestore needs an empty constructor. */
    public OrderItem() {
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

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public long getUnitPriceMillimes() {
        return unitPriceMillimes;
    }

    public void setUnitPriceMillimes(long unitPriceMillimes) {
        this.unitPriceMillimes = unitPriceMillimes;
    }

    public long getLineTotalMillimes() {
        return lineTotalMillimes;
    }

    public void setLineTotalMillimes(long lineTotalMillimes) {
        this.lineTotalMillimes = lineTotalMillimes;
    }
}
