package com.example.myapplication;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Central DataManager repository connected with Firebase Cloud Firestore
public class DataManager {

    public interface DataChangeListener {
        void onDataChanged();
    }

    private static final ArrayList<Location> locationList = new ArrayList<>();
    private static final ArrayList<Item> itemList = new ArrayList<>();
    private static final ArrayList<Alert> alertList = new ArrayList<>();
    private static final List<DataChangeListener> listeners = new ArrayList<>();

    private static final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private static boolean isInitialized = false;

    private static int latestTemp = 24;
    private static int latestHumidity = 55;

    public static void addDataChangeListener(DataChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public static void removeDataChangeListener(DataChangeListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    private static void notifyListeners() {
        for (DataChangeListener listener : new ArrayList<>(listeners)) {
            if (listener != null) {
                listener.onDataChanged();
            }
        }
    }

    // Real-Time Listener to sync Cloud Firestore data with local lists
    public static void initFirestoreSync(final DataChangeListener listener) {
        if (listener != null) {
            addDataChangeListener(listener);
        }

        if (isInitialized) {
            if (listener != null) {
                listener.onDataChanged();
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
                if (locationList.isEmpty()) {
                    seedDefaultLocations();
                }
                notifyListeners();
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
                if (itemList.isEmpty()) {
                    seedDefaultItems();
                }
                checkItemExpirations();
                notifyListeners();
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
                notifyListeners();
            }
        });
    }

    private static void seedDefaultLocations() {
        addLocation(new Location("Main Closet", 0));
        addLocation(new Location("Pantry", 0));
        addLocation(new Location("Cold Storage", 0));
        addLocation(new Location("Warehouse Unit A", 0));
    }

    private static void seedDefaultItems() {
        addItem(new Item("Insulin Vaccines", "Medical", 15, "Cold Storage", "2026-12-31", "Good"));
        addItem(new Item("Organic Dairy Milk", "Food", 8, "Pantry", "2025-05-10", "Good"));
        addItem(new Item("First Aid Emergency Kit", "Medical", 4, "Main Closet", "2027-01-01", "Good"));
    }

    // --- Locations Methods ---
    public static ArrayList<Location> getLocations() {
        return locationList;
    }

    public static void addLocation(Location location) {
        db.collection("locations").add(location);
    }

    public static int getItemCountForLocation(String locationName) {
        if (locationName == null) return 0;
        int total = 0;
        for (Item item : itemList) {
            if (locationName.equalsIgnoreCase(item.getLocation())) {
                total += item.getQuantity();
            }
        }
        return total;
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
    public static void deleteItem(Item item) {
        if (item != null && item.getDocumentId() != null) {
            db.collection("items").document(item.getDocumentId()).delete();
        } else if (item != null) {
            itemList.remove(item);
            notifyListeners();
        }
    }

    public static void deleteItem(int position) {
        if (position >= 0 && position < itemList.size()) {
            Item item = itemList.get(position);
            deleteItem(item);
        }
    }

    // --- Expiration Alert Checker ---
    private static void checkItemExpirations() {
        String currentTime = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
        for (Item item : itemList) {
            if ("Expired".equalsIgnoreCase(item.getCondition())) {
                boolean exists = false;
                for (Alert a : alertList) {
                    if (a.getMessage() != null && a.getMessage().contains(item.getName())) {
                        exists = true;
                        break;
                    }
                }
                if (!exists) {
                    addAlert(new Alert("Item EXPIRED: " + item.getName() + " in " + item.getLocation(), item.getLocation(), currentTime, "Expiration"));
                }
            }
        }
    }

    // --- Sensor Readings & Server Logging ---
    public static void saveSensorReading(String location, int temp, int humidity, String status) {
        latestTemp = temp;
        latestHumidity = humidity;
        Map<String, Object> reading = new HashMap<>();
        reading.put("location", location);
        reading.put("temperature", temp);
        reading.put("humidity", humidity);
        reading.put("status", status);
        reading.put("timestamp", System.currentTimeMillis());

        db.collection("sensor_readings").add(reading);
        notifyListeners();
    }

    public static String getLatestSensorReadingSummary() {
        return latestTemp + "°C / " + latestHumidity + "%";
    }

    public static void setLatestSensorReading(int temp, int humidity) {
        latestTemp = temp;
        latestHumidity = humidity;
        notifyListeners();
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
        notifyListeners();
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
