package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

// Activity for Alerts and Notifications with Firestore integration
public class AlertsActivity extends AppCompatActivity {

    private Button btnClearAlerts;
    private TextView tvNoAlerts;
    private ListView lvAlerts;

    private ArrayList<Alert> alertList;
    private AlertAdapter alertAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alerts);

        // Show back button on ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_alerts);
        }

        // Initialize UI components
        btnClearAlerts = findViewById(R.id.btnClearAlerts);
        tvNoAlerts = findViewById(R.id.tvNoAlerts);
        lvAlerts = findViewById(R.id.lvAlerts);

        // Fetch alerts from DataManager
        alertList = DataManager.getAlerts();

        // Set adapter
        alertAdapter = new AlertAdapter(this, alertList);
        lvAlerts.setAdapter(alertAdapter);

        // Enable real-time Firestore sync
        DataManager.initFirestoreSync(new Runnable() {
            @Override
            public void run() {
                alertAdapter.notifyDataSetChanged();
                checkEmptyState();
            }
        });

        // Check list state
        checkEmptyState();

        // Clear All Alerts button click listener -> deletes from Cloud Firestore
        btnClearAlerts.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DataManager.clearAlerts();
                alertAdapter.notifyDataSetChanged();
                checkEmptyState();
                Toast.makeText(AlertsActivity.this, getString(R.string.toast_alerts_cleared), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkEmptyState() {
        if (alertList.isEmpty()) {
            lvAlerts.setVisibility(View.GONE);
            tvNoAlerts.setVisibility(View.VISIBLE);
        } else {
            lvAlerts.setVisibility(View.VISIBLE);
            tvNoAlerts.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (alertAdapter != null) {
            alertAdapter.notifyDataSetChanged();
            checkEmptyState();
        }
    }

    // Handle ActionBar back arrow click
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
