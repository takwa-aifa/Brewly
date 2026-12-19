package com.brewly.app.data.model;

/** An optional extra, such as a syrup. */
public class ProductExtra {

    private String id = "";
    private String name = "";
    private long priceMillimes;

    /** Firestore needs an empty constructor. */
    public ProductExtra() {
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

    public long getPriceMillimes() {
        return priceMillimes;
    }

    public void setPriceMillimes(long priceMillimes) {
        this.priceMillimes = priceMillimes;
    }
}
