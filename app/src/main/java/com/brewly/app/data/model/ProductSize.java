package com.brewly.app.data.model;

/** One size of a product, with the amount it adds to the base price. */
public class ProductSize {

    private String id = "";
    private String name = "";
    private long priceDeltaMillimes;

    /** Firestore needs an empty constructor. */
    public ProductSize() {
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

    public long getPriceDeltaMillimes() {
        return priceDeltaMillimes;
    }

    public void setPriceDeltaMillimes(long priceDeltaMillimes) {
        this.priceDeltaMillimes = priceDeltaMillimes;
    }
}
