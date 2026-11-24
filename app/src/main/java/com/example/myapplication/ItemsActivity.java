package com.example.myapplication;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

// Activity for Item Management (viewing, adding, updating, deleting items)
public class ItemsActivity extends AppCompatActivity {

    private EditText etItemName;
    private EditText etItemQuantity;
    private Spinner spCategory;
    private Spinner spLocation;
    private Spinner spCondition;
    private EditText etExpiryDate;
    private Button btnSaveItem;
    private ListView lvItems;

    private ArrayList<Item> displayList;
    private ItemAdapter itemAdapter;

    private String[] categoriesArray = {"General", "Food", "Medical", "Tools", "Electronics"};
    private String[] conditionsArray = {"Good", "Damaged", "Expired"};
    private ArrayList<String> locationNamesList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_items);

        // Show back button on ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_items);
        }

        // Initialize UI components
        etItemName = findViewById(R.id.etItemName);
        etItemQuantity = findViewById(R.id.etItemQuantity);
        spCategory = findViewById(R.id.spCategory);
        spLocation = findViewById(R.id.spLocation);
        spCondition = findViewById(R.id.spCondition);
        etExpiryDate = findViewById(R.id.etExpiryDate);
        btnSaveItem = findViewById(R.id.btnSaveItem);
        lvItems = findViewById(R.id.lvItems);

        // Populate Category Spinner
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categoriesArray);
        spCategory.setAdapter(catAdapter);

        // Dynamically load location names from DataManager into Location Spinner
        locationNamesList = new ArrayList<>();
        for (Location loc : DataManager.getLocations()) {
            locationNamesList.add(loc.getName());
        }
        ArrayAdapter<String> locAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, locationNamesList);
        spLocation.setAdapter(locAdapter);

        // Load Condition options into Condition Spinner
        ArrayAdapter<String> condAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, conditionsArray);
        spCondition.setAdapter(condAdapter);

        // Fetch item list from DataManager
        displayList = DataManager.getItems();

        // Check if filtered location was passed from Locations screen
        String filterLocation = getIntent().getStringExtra("FILTER_LOCATION");
        if (filterLocation != null && !filterLocation.isEmpty()) {
            int spinnerPos = locationNamesList.indexOf(filterLocation);
            if (spinnerPos >= 0) {
                spLocation.setSelection(spinnerPos);
            }
        }

        // Set custom adapter for ListView
        itemAdapter = new ItemAdapter(this, displayList);
        lvItems.setAdapter(itemAdapter);

        // Real-time Firestore Sync
        DataManager.initFirestoreSync(new Runnable() {
            @Override
            public void run() {
                itemAdapter.notifyDataSetChanged();
            }
        });

        // Save Item button click listener -> saves to Cloud Firestore
        btnSaveItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etItemName.getText().toString().trim();
                String qtyStr = etItemQuantity.getText().toString().trim();
                String category = spCategory.getSelectedItem() != null ? spCategory.getSelectedItem().toString() : "General";
                String location = spLocation.getSelectedItem() != null ? spLocation.getSelectedItem().toString() : "Storage";
                String condition = spCondition.getSelectedItem().toString();
                String expiry = etExpiryDate.getText().toString().trim();

                // Validation
                if (name.isEmpty() || qtyStr.isEmpty() || expiry.isEmpty()) {
                    Toast.makeText(ItemsActivity.this, getString(R.string.toast_fill_fields), Toast.LENGTH_SHORT).show();
                } else {
                    int qty = Integer.parseInt(qtyStr);
                    // Add new item to Cloud Firestore via DataManager
                    Item newItem = new Item(name, category, qty, location, expiry, condition);
                    DataManager.addItem(newItem);
                    itemAdapter.notifyDataSetChanged();

                    // Clear form inputs
                    etItemName.setText("");
                    etItemQuantity.setText("");
                    etExpiryDate.setText("");

                    Toast.makeText(ItemsActivity.this, getString(R.string.toast_item_added), Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Long click listener on ListView rows for item deletion from Firestore
        lvItems.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, final int position, long id) {
                // Show AlertDialog to confirm deletion
                new AlertDialog.Builder(ItemsActivity.this)
                        .setTitle(R.string.dialog_delete_title)
                        .setMessage(R.string.dialog_delete_msg)
                        .setPositiveButton(R.string.btn_delete, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                DataManager.deleteItem(position);
                                itemAdapter.notifyDataSetChanged();
                                Toast.makeText(ItemsActivity.this, getString(R.string.toast_item_deleted), Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton(R.string.btn_cancel, null)
                        .show();
                return true;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (itemAdapter != null) {
            itemAdapter.notifyDataSetChanged();
        }
    }

    // Handle ActionBar back arrow click
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
