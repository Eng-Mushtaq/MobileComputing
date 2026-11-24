package com.example.myapplication;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;

// Central DataManager repository connected with Firebase Cloud Firestore
public class DataManager {

    private static ArrayList<Location> locationList = new ArrayList<>();
    private static ArrayList<Item> itemList = new ArrayList<>();
    private static ArrayList<Alert> alertList = new ArrayList<>();

    private static FirebaseFirestore db = FirebaseFirestore.getInstance();
    private static boolean isInitialized = false;

    // Real-Time Listener to sync Cloud Firestore data with local lists
    public static void initFirestoreSync(final Runnable onDataChanged) {
        if (isInitialized) {
            if (onDataChanged != null) {
                onDataChanged.run();
            }
            return;
        }
        isInitialized = true;

        // 1. Sync Locations Collection
        db.collection("locations").addSnapshotListener((value, error) -> {
            if (value != null) {
                locationList.clear();
                for (DocumentSnapshot doc : value.getDocuments()) {
                    Location loc = doc.toObject(Location.class);
                    if (loc != null) {
                        loc.setDocumentId(doc.getId());
                        locationList.add(loc);
                    }
                }
                if (onDataChanged != null) {
                    onDataChanged.run();
                }
            }
        });

        // 2. Sync Items Collection
        db.collection("items").addSnapshotListener((value, error) -> {
            if (value != null) {
                itemList.clear();
                for (DocumentSnapshot doc : value.getDocuments()) {
                    Item item = doc.toObject(Item.class);
                    if (item != null) {
                        item.setDocumentId(doc.getId());
                        itemList.add(item);
                    }
                }
                if (onDataChanged != null) {
                    onDataChanged.run();
                }
            }
        });

        // 3. Sync Alerts Collection
        db.collection("alerts").orderBy("timestamp", Query.Direction.DESCENDING).addSnapshotListener((value, error) -> {
            if (value != null) {
                alertList.clear();
                for (DocumentSnapshot doc : value.getDocuments()) {
                    Alert alert = doc.toObject(Alert.class);
                    if (alert != null) {
                        alert.setDocumentId(doc.getId());
                        alertList.add(alert);
                    }
                }
                if (onDataChanged != null) {
                    onDataChanged.run();
                }
            }
        });
    }

    // --- Locations Methods ---
    public static ArrayList<Location> getLocations() {
        return locationList;
    }

    public static void addLocation(Location location) {
        db.collection("locations").add(location);
    }

    // --- Items Methods ---
    public static ArrayList<Item> getItems() {
        return itemList;
    }

    public static void addItem(Item item) {
        db.collection("items").add(item);
    }

    // Update item quantity in Firestore
    public static void updateItemQuantity(Item item, int newQuantity) {
        item.setQuantity(newQuantity);
        if (item.getDocumentId() != null) {
            db.collection("items").document(item.getDocumentId())
                    .update("quantity", newQuantity);
        }
    }

    // Delete item from Firestore
    public static void deleteItem(int position) {
        if (position >= 0 && position < itemList.size()) {
            Item item = itemList.get(position);
            if (item.getDocumentId() != null) {
                db.collection("items").document(item.getDocumentId()).delete();
            } else {
                itemList.remove(position);
            }
        }
    }

    // --- Alerts Methods ---
    public static ArrayList<Alert> getAlerts() {
        return alertList;
    }

    public static void addAlert(Alert alert) {
        db.collection("alerts").add(alert);
    }

    public static void clearAlerts() {
        for (Alert alert : alertList) {
            if (alert.getDocumentId() != null) {
                db.collection("alerts").document(alert.getDocumentId()).delete();
            }
        }
        alertList.clear();
    }

    // --- Summary Metrics Helpers ---
    public static int getTotalItemsCount() {
        int total = 0;
        for (Item item : itemList) {
            total += item.getQuantity();
        }
        return total;
    }

    public static int getTotalLocationsCount() {
        return locationList.size();
    }

    public static int getActiveAlertsCount() {
        return alertList.size();
    }
}
