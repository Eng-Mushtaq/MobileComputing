package com.example.myapplication;

// Model class for stored items with Firestore integration
public class Item {
    private String documentId;
    private String name;
    private String category;
    private int quantity;
    private String location;
    private String expiryDate;
    private String condition;

    // Required empty constructor for Firestore
    public Item() {
    }

    // Constructor to initialize an Item
    public Item(String name, String category, int quantity, String location, String expiryDate, String condition) {
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.location = location;
        this.expiryDate = expiryDate;
        this.condition = condition;
    }

    // Getters and Setters
    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }
}
