package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

// Activity for Home Dashboard with Card-based UI
public class HomeActivity extends AppCompatActivity {

    private TextView tvWelcome;
    private TextView tvTotalItems;
    private TextView tvTotalLocations;
    private TextView tvActiveAlerts;
    private TextView tvEnvStatus;

    private LinearLayout cardLocations;
    private LinearLayout cardItems;
    private LinearLayout cardMonitoring;
    private LinearLayout cardAlerts;
    private Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Set title for Home Screen
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.title_home);
        }

        // Initialize UI components using findViewById
        tvWelcome = findViewById(R.id.tvWelcome);
        tvTotalItems = findViewById(R.id.tvTotalItems);
        tvTotalLocations = findViewById(R.id.tvTotalLocations);
        tvActiveAlerts = findViewById(R.id.tvActiveAlerts);
        tvEnvStatus = findViewById(R.id.tvEnvStatus);

        cardLocations = findViewById(R.id.cardLocations);
        cardItems = findViewById(R.id.cardItems);
        cardMonitoring = findViewById(R.id.cardMonitoring);
        cardAlerts = findViewById(R.id.cardAlerts);
        btnLogout = findViewById(R.id.btnLogout);

        // Display logged in user email in welcome header if available
        if (FirebaseAuth.getInstance().getCurrentUser() != null && FirebaseAuth.getInstance().getCurrentUser().getEmail() != null) {
            tvWelcome.setText("Welcome, " + FirebaseAuth.getInstance().getCurrentUser().getEmail() + "!");
        }

        // Feature Card 1: Storage Locations
        cardLocations.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, LocationsActivity.class);
                startActivity(intent);
            }
        });

        // Feature Card 2: Item Management
        cardItems.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, ItemsActivity.class);
                startActivity(intent);
            }
        });

        // Feature Card 3: Environmental Monitoring
        cardMonitoring.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, MonitoringActivity.class);
                startActivity(intent);
            }
        });

        // Feature Card 4: Alerts and Notifications
        cardAlerts.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, AlertsActivity.class);
                startActivity(intent);
            }
        });

        // Logout button click
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Sign out from Firebase Auth
                FirebaseAuth.getInstance().signOut();

                Toast.makeText(HomeActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
                startActivity(intent);
                finish(); // Close home screen
            }
        });

        // Initialize real-time Firestore sync and load metrics
        DataManager.initFirestoreSync(new Runnable() {
            @Override
            public void run() {
                updateDashboardMetrics();
            }
        });

        updateDashboardMetrics();
    }

    // Refresh metrics when returning to Home Dashboard
    @Override
    protected void onResume() {
        super.onResume();
        updateDashboardMetrics();
    }

    // Dynamic metrics calculation from DataManager
    private void updateDashboardMetrics() {
        tvTotalItems.setText(String.valueOf(DataManager.getTotalItemsCount()));
        tvTotalLocations.setText(String.valueOf(DataManager.getTotalLocationsCount()));
        tvActiveAlerts.setText(String.valueOf(DataManager.getActiveAlertsCount()));
    }
}
