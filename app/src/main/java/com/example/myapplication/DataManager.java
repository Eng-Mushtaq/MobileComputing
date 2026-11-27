package com.example.myapplication;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.SetOptions;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Central DataManager repository connected with Firebase Cloud Firestore scoped per user ID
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
    private static String lastUserId = null;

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

    private static String getUserId() {
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            return FirebaseAuth.getInstance().getCurrentUser().getUid();
        }
        return "default_user";
    }

    // Real-Time Listener to sync Cloud Firestore data with local lists per user ID
    public static void initFirestoreSync(final DataChangeListener listener) {
        if (listener != null) {
            addDataChangeListener(listener);
        }

        String currentUserId = getUserId();
        if (isInitialized && lastUserId != null && lastUserId.equals(currentUserId)) {
            if (listener != null) {
                listener.onDataChanged();
            }
            return;
        }

        lastUserId = currentUserId;
        isInitialized = true;

        // 1. Sync Locations Collection
        db.collection("users").document(currentUserId).collection("locations").addSnapshotListener((value, error) -> {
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
        db.collection("users").document(currentUserId).collection("items").addSnapshotListener((value, error) -> {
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
        db.collection("users").document(currentUserId).collection("alerts").orderBy("timestamp", Query.Direction.DESCENDING).addSnapshotListener((value, error) -> {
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

    // --- Locations CRUD Methods ---
    public static ArrayList<Location> getLocations() {
        return locationList;
    }

    public static void addLocation(Location location) {
        db.collection("users").document(getUserId()).collection("locations").add(location);
    }

    public static void updateLocation(Location location, String newName) {
        if (location != null && location.getDocumentId() != null) {
            location.setName(newName);
            db.collection("users").document(getUserId()).collection("locations")
                    .document(location.getDocumentId())
                    .update("name", newName);
            notifyListeners();
        }
    }

    public static void deleteLocation(Location location) {
        if (location != null && location.getDocumentId() != null) {
            db.collection("users").document(getUserId()).collection("locations")
                    .document(location.getDocumentId()).delete();
        } else if (location != null) {
            locationList.remove(location);
            notifyListeners();
        }
    }

    public static void deleteLocation(int position) {
        if (position >= 0 && position < locationList.size()) {
            deleteLocation(locationList.get(position));
        }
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

    // --- Items CRUD Methods ---
    public static ArrayList<Item> getItems() {
        return itemList;
    }

    public static void addItem(Item item) {
        db.collection("users").document(getUserId()).collection("items").add(item);
    }

    public static void updateItem(Item item, String name, String category, int quantity, String location, String expiryDate, String condition) {
        if (item != null && item.getDocumentId() != null) {
            item.setName(name);
            item.setCategory(category);
            item.setQuantity(quantity);
            item.setLocation(location);
            item.setExpiryDate(expiryDate);
            item.setCondition(condition);

            Map<String, Object> map = new HashMap<>();
            map.put("name", name);
            map.put("category", category);
            map.put("quantity", quantity);
            map.put("location", location);
            map.put("expiryDate", expiryDate);
            map.put("condition", condition);

            db.collection("users").document(getUserId()).collection("items")
                    .document(item.getDocumentId())
                    .set(map, SetOptions.merge());
            notifyListeners();
        }
    }

    public static void updateItemQuantity(Item item, int newQuantity) {
        item.setQuantity(newQuantity);
        if (item.getDocumentId() != null) {
            db.collection("users").document(getUserId()).collection("items")
                    .document(item.getDocumentId())
                    .update("quantity", newQuantity);
        }
    }

    public static void deleteItem(Item item) {
        if (item != null && item.getDocumentId() != null) {
            db.collection("users").document(getUserId()).collection("items")
                    .document(item.getDocumentId()).delete();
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

        db.collection("users").document(getUserId()).collection("sensor_readings").add(reading);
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
        db.collection("users").document(getUserId()).collection("alerts").add(alert);
    }

    public static void clearAlerts() {
        for (Alert alert : alertList) {
            if (alert.getDocumentId() != null) {
                db.collection("users").document(getUserId()).collection("alerts").document(alert.getDocumentId()).delete();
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
