package com.example.myapplication;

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
public class MonitoringActivity extends AppCompatActivity {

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

    private ArrayList<String> locationsArray;
    private Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_monitoring);

        // Show back button on ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_monitoring);
        }

        // Initialize UI components
        spLocation = findViewById(R.id.spLocation);
        tvTemperature = findViewById(R.id.tvTemperature);
        tvHumidity = findViewById(R.id.tvHumidity);
        tvTempStatus = findViewById(R.id.tvTempStatus);
        tvHumidityStatus = findViewById(R.id.tvHumidityStatus);
        tvWarningMessage = findViewById(R.id.tvWarningMessage);
        btnRefresh = findViewById(R.id.btnRefresh);

        // Load dynamic locations from DataManager
        locationsArray = new ArrayList<>();
        for (Location loc : DataManager.getLocations()) {
            locationsArray.add(loc.getName());
        }

        // Set up location Spinner
        ArrayAdapter<String> locAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, locationsArray);
        spLocation.setAdapter(locAdapter);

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
        btnRefresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                generateDummyReadings();
            }
        });

        // Initial reading
        generateDummyReadings();
    }

    // Generates dummy random readings for temperature (15 - 40 °C) and humidity (20 - 90 %)
    // TODO: replace with real sensor data / Firebase IoT readings later
    private void generateDummyReadings() {
        int temp = random.nextInt(26) + 15; // Random number between 15 and 40
        int humidity = random.nextInt(71) + 20; // Random number between 20 and 90

        tvTemperature.setText(temp + " °C");
        tvHumidity.setText(humidity + " %");

        boolean isWarning = false;
        String selectedLocation = spLocation.getSelectedItem() != null ? spLocation.getSelectedItem().toString() : "Storage";
        String currentTime = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());

        // Check temperature threshold
        if (temp > TEMP_MAX) {
            tvTempStatus.setText(R.string.status_too_high);
            tvTempStatus.setTextColor(Color.parseColor("#C62828"));
            tvTempStatus.setBackgroundResource(R.drawable.badge_danger);
            isWarning = true;

            // Automatically log alert
            DataManager.addAlert(new Alert("High temp in " + selectedLocation + ": " + temp + "°C", selectedLocation, currentTime, "Temperature"));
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

            // Automatically log alert
            DataManager.addAlert(new Alert("High humidity in " + selectedLocation + ": " + humidity + "%", selectedLocation, currentTime, "Humidity"));
        } else {
            tvHumidityStatus.setText(R.string.status_normal);
            tvHumidityStatus.setTextColor(Color.parseColor("#2E7D32")); // Green
            tvHumidityStatus.setBackgroundResource(R.drawable.badge_good);
        }

        // Display warning banner if any threshold is exceeded
        if (isWarning) {
            tvWarningMessage.setVisibility(View.VISIBLE);
            Toast.makeText(this, "Threshold exceeded! Alert logged.", Toast.LENGTH_SHORT).show();
        } else {
            tvWarningMessage.setVisibility(View.GONE);
        }
    }

    // Handle ActionBar back arrow click
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
