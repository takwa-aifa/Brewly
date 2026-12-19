package com.brewly.app.data.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** A document of the "orders" collection. The id is the document id. */
public class Order {

    private static final int NUMBER_LENGTH = 5;

    private String id = "";
    private String userId = "";
    private String customerName = "";
    private String orderNumber = "";
    private List<OrderItem> items = new ArrayList<>();
    private long totalMillimes;
    private String note = "";
    private String paymentMethod = "";
    private String status = "";
    private Date createdAt;
    private Date updatedAt;

    /** Firestore needs an empty constructor. */
    public Order() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public long getTotalMillimes() {
        return totalMillimes;
    }

    public void setTotalMillimes(long totalMillimes) {
        this.totalMillimes = totalMillimes;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    /** The status as an enum, which is safer to use in the code than the saved text. */
    public OrderStatus readStatus() {
        return OrderStatus.fromName(status);
    }

    /** The short number that the customer shows at the counter. */
    public static String createNumber(String orderId) {
        return orderId.substring(0, NUMBER_LENGTH).toUpperCase(Locale.ROOT);
    }
}
