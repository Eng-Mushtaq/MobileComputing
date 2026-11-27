package com.example.myapplication;

// Model class for Storage Locations with Firestore integration
public class Location {
    private String documentId;
    private String name;
    private int itemCount;

    // Required empty constructor for Firestore
    public Location() {
    }

    // Constructor
    public Location(String name, int itemCount) {
        this.name = name;
        this.itemCount = itemCount;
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

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }
}
