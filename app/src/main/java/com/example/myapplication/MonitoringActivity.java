package com.example.myapplication;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

// Activity for Environmental Monitoring (Temperature and Humidity)
public class MonitoringActivity extends AppCompatActivity implements DataManager.DataChangeListener {

    // Threshold constants for safety limits
    private final int TEMP_MAX = 30; // Max normal temperature in Celsius
    private final int HUMIDITY_MAX = 70; // Max normal humidity in percentage

    private Spinner spLocation;
    private TextView tvTemperature;
    private TextView tvHumidity;
    private TextView tvTempStatus;
    private TextView tvHumidityStatus;
    private TextView tvWarningMessage;
    private Button btnRefresh;

    private final ArrayList<String> locationsArray = new ArrayList<>();
    private ArrayAdapter<String> locAdapter;
    private final Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_monitoring);

        // Setup Bottom Navigation Bar & Header
        BottomNavHelper.setup(this, R.id.nav_monitoring);
        HeaderHelper.setup(this);

        // Initialize UI components
        spLocation = findViewById(R.id.spLocation);
        tvTemperature = findViewById(R.id.tvTemperature);
        tvHumidity = findViewById(R.id.tvHumidity);
        tvTempStatus = findViewById(R.id.tvTempStatus);
        tvHumidityStatus = findViewById(R.id.tvHumidityStatus);
        tvWarningMessage = findViewById(R.id.tvWarningMessage);
        btnRefresh = findViewById(R.id.btnRefresh);

        // Location Spinner adapter
        locAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, locationsArray);
        spLocation.setAdapter(locAdapter);

        // Sync locations
        updateLocationsList();

        // Enable Firestore sync
        DataManager.initFirestoreSync(this);

        // Spinner item selected listener
        spLocation.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                generateDummyReadings();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Refresh button click listener
        btnRefresh.setOnClickListener(v -> generateDummyReadings());

        // Initial reading
        generateDummyReadings();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        BottomNavHelper.syncSelection(this, R.id.nav_monitoring);
    }

    private void updateLocationsList() {
        locationsArray.clear();
        for (Location loc : DataManager.getLocations()) {
            locationsArray.add(loc.getName());
        }
        if (locationsArray.isEmpty()) {
            locationsArray.add("Main Closet");
            locationsArray.add("Pantry");
            locationsArray.add("Cold Storage");
        }
        if (locAdapter != null) {
            locAdapter.notifyDataSetChanged();
        }
    }

    // Generates IoT readings for temperature (15 - 40 °C) and humidity (20 - 90 %)
    // Saves sensor data to Cloud Firestore server and triggers system alerts on threshold breach
    private void generateDummyReadings() {
        int temp = random.nextInt(26) + 15; // Random number between 15 and 40
        int humidity = random.nextInt(71) + 20; // Random number between 20 and 90

        tvTemperature.setText(temp + " °C");
        tvHumidity.setText(humidity + " %");

        boolean isWarning = false;
        String selectedLocation = spLocation.getSelectedItem() != null ? spLocation.getSelectedItem().toString() : "Main Storage";
        String currentTime = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());

        // Update latest sensor status in DataManager
        DataManager.setLatestSensorReading(temp, humidity);

        // Check temperature threshold
        if (temp > TEMP_MAX) {
            tvTempStatus.setText(R.string.status_too_high);
            tvTempStatus.setTextColor(Color.parseColor("#C62828"));
            tvTempStatus.setBackgroundResource(R.drawable.badge_danger);
            isWarning = true;

            // Automatically log alert to Firestore & trigger System Notification
            String msg = "High temp in " + selectedLocation + ": " + temp + "°C (Limit: " + TEMP_MAX + "°C)";
            DataManager.addAlert(new Alert(msg, selectedLocation, currentTime, "Temperature"));
            NotificationHelper.showNotification(this, "⚠️ Temperature Threshold Warning!", msg);
        } else {
            tvTempStatus.setText(R.string.status_normal);
            tvTempStatus.setTextColor(Color.parseColor("#2E7D32")); // Green
            tvTempStatus.setBackgroundResource(R.drawable.badge_good);
        }

        // Check humidity threshold
        if (humidity > HUMIDITY_MAX) {
            tvHumidityStatus.setText(R.string.status_too_high);
            tvHumidityStatus.setTextColor(Color.parseColor("#C62828"));
            tvHumidityStatus.setBackgroundResource(R.drawable.badge_danger);
            isWarning = true;

            // Automatically log alert to Firestore & trigger System Notification
            String msg = "High humidity in " + selectedLocation + ": " + humidity + "% (Limit: " + HUMIDITY_MAX + "%)";
            DataManager.addAlert(new Alert(msg, selectedLocation, currentTime, "Humidity"));
            NotificationHelper.showNotification(this, "⚠️ Humidity Threshold Warning!", msg);
        } else {
            tvHumidityStatus.setText(R.string.status_normal);
            tvHumidityStatus.setTextColor(Color.parseColor("#2E7D32")); // Green
            tvHumidityStatus.setBackgroundResource(R.drawable.badge_good);
        }

        // Save sensor reading record to Cloud Firestore Server
        DataManager.saveSensorReading(selectedLocation, temp, humidity, isWarning ? "Warning" : "Normal");

        // Display warning banner if any threshold is exceeded
        if (isWarning) {
            tvWarningMessage.setVisibility(View.VISIBLE);
            Toast.makeText(this, "Threshold exceeded! Reading saved to server & alert sent.", Toast.LENGTH_SHORT).show();
        } else {
            tvWarningMessage.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDataChanged() {
        updateLocationsList();
    }

    @Override
    protected void onResume() {
        super.onResume();
        DataManager.addDataChangeListener(this);
        BottomNavHelper.syncSelection(this, R.id.nav_monitoring);
        HeaderHelper.setup(this);
        updateLocationsList();
    }

    @Override
    protected void onPause() {
        super.onPause();
        DataManager.removeDataChangeListener(this);
    }
}
