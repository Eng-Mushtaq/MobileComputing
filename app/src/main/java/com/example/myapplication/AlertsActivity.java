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
public class AlertsActivity extends AppCompatActivity implements DataManager.DataChangeListener {

    private Button btnClearAlerts;
    private TextView tvNoAlerts;
    private ListView lvAlerts;

    private ArrayList<Alert> alertList;
    private AlertAdapter alertAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alerts);

        // Setup Header
        HeaderHelper.setup(this);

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
        DataManager.initFirestoreSync(this);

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
        if (alertList == null || alertList.isEmpty()) {
            lvAlerts.setVisibility(View.GONE);
            tvNoAlerts.setVisibility(View.VISIBLE);
        } else {
            lvAlerts.setVisibility(View.VISIBLE);
            tvNoAlerts.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDataChanged() {
        if (alertAdapter != null) {
            alertAdapter.notifyDataSetChanged();
            checkEmptyState();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        DataManager.addDataChangeListener(this);
        HeaderHelper.setup(this);
        if (alertAdapter != null) {
            alertAdapter.notifyDataSetChanged();
            checkEmptyState();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        DataManager.removeDataChangeListener(this);
    }
}
