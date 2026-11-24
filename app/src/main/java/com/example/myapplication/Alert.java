package com.example.myapplication;

// Model class for Alerts and Notifications with Firestore integration
public class Alert {
    private String documentId;
    private String message;
    private String location;
    private String timestamp;
    private String type; // Temperature, Humidity, Expiration

    // Required empty constructor for Firestore
    public Alert() {
    }

    // Constructor
    public Alert(String message, String location, String timestamp, String type) {
        this.message = message;
        this.location = location;
        this.timestamp = timestamp;
        this.type = type;
    }

    // Getters and Setters
    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public String getMessage() {
        return message;
    }

    public String getLocation() {
        return location;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getType() {
        return type;
    }
}
