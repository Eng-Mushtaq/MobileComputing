package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

// Activity for displaying, adding, updating, and deleting Storage Locations with Firestore backend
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

        // Setup Bottom Navigation Bar & Header
        BottomNavHelper.setup(this, R.id.nav_locations);
        HeaderHelper.setup(this);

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
                    DataManager.addLocation(new Location(newName, 0));
                    locationAdapter.notifyDataSetChanged();
                    etLocationName.setText("");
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

                Intent intent = new Intent(LocationsActivity.this, ItemsActivity.class);
                intent.putExtra("FILTER_LOCATION", selectedLocation.getName());
                startActivity(intent);
            }
        });

        // ListView long click listener for Edit / Delete CRUD operations
        lvLocations.setOnItemLongClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= locationList.size()) return true;
            Location selectedLocation = locationList.get(position);

            CharSequence[] options = {"Edit Location Name", "Delete Location"};
            new AlertDialog.Builder(LocationsActivity.this)
                    .setTitle(selectedLocation.getName())
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            showEditLocationDialog(selectedLocation);
                        } else if (which == 1) {
                            DataManager.deleteLocation(selectedLocation);
                            Toast.makeText(LocationsActivity.this, "Location deleted", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .show();
            return true;
        });
    }

    private void showEditLocationDialog(final Location location) {
        final EditText input = new EditText(this);
        input.setText(location.getName());
        input.setSelection(input.getText().length());

        new AlertDialog.Builder(this)
                .setTitle("Edit Location")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName = input.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        DataManager.updateLocation(location, newName);
                        Toast.makeText(LocationsActivity.this, "Location updated", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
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
        HeaderHelper.setup(this);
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
