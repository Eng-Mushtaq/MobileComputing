package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

// Activity for displaying and adding Storage Locations with Firestore backend
public class LocationsActivity extends AppCompatActivity implements DataManager.DataChangeListener {

    private EditText etLocationName;
    private Button btnAddLocation;
    private ListView lvLocations;

    private ArrayList<Location> locationList;
    private LocationAdapter locationAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_locations);

        // Setup Bottom Navigation Bar
        BottomNavHelper.setup(this, R.id.nav_locations);

        // Initialize UI elements
        etLocationName = findViewById(R.id.etLocationName);
        btnAddLocation = findViewById(R.id.btnAddLocation);
        lvLocations = findViewById(R.id.lvLocations);

        // Fetch location list from DataManager
        locationList = DataManager.getLocations();

        // Set adapter for ListView
        locationAdapter = new LocationAdapter(this, locationList);
        lvLocations.setAdapter(locationAdapter);

        // Enable real-time Firestore sync
        DataManager.initFirestoreSync(this);

        // Add Location button click listener
        btnAddLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newName = etLocationName.getText().toString().trim();
                if (!newName.isEmpty()) {
                    // Add new location to Cloud Firestore
                    DataManager.addLocation(new Location(newName, 0));
                    locationAdapter.notifyDataSetChanged();
                    etLocationName.setText(""); // Clear input
                    Toast.makeText(LocationsActivity.this, getString(R.string.toast_location_added), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(LocationsActivity.this, getString(R.string.toast_fill_fields), Toast.LENGTH_SHORT).show();
                }
            }
        });

        // ListView item click listener: opens Items screen filtered by clicked location
        lvLocations.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Location selectedLocation = locationList.get(position);
                Toast.makeText(LocationsActivity.this, "Viewing items in: " + selectedLocation.getName(), Toast.LENGTH_SHORT).show();

                // Navigate to ItemsActivity with filter extra
                Intent intent = new Intent(LocationsActivity.this, ItemsActivity.class);
                intent.putExtra("FILTER_LOCATION", selectedLocation.getName());
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        BottomNavHelper.syncSelection(this, R.id.nav_locations);
    }

    @Override
    public void onDataChanged() {
        if (locationAdapter != null) {
            locationAdapter.notifyDataSetChanged();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        DataManager.addDataChangeListener(this);
        BottomNavHelper.syncSelection(this, R.id.nav_locations);
        if (locationAdapter != null) {
            locationAdapter.notifyDataSetChanged();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        DataManager.removeDataChangeListener(this);
    }
}
