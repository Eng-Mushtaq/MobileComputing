package com.example.myapplication;

import android.app.DatePickerDialog;
import android.content.Intent;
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
import java.util.Calendar;
import java.util.Locale;

// Activity for Item Management (viewing, adding, updating, deleting items) with full CRUD & Firestore
public class ItemsActivity extends AppCompatActivity implements DataManager.DataChangeListener {

    private EditText etItemName;
    private EditText etItemQuantity;
    private Spinner spCategory;
    private Spinner spLocation;
    private Spinner spCondition;
    private EditText etExpiryDate;
    private Button btnSaveItem;
    private Spinner spFilterLocation;
    private ListView lvItems;

    private final ArrayList<Item> displayList = new ArrayList<>();
    private ItemAdapter itemAdapter;
    private Item itemBeingUpdated = null;

    private final String[] categoriesArray = {"General", "Food", "Medical", "Cosmetics", "Tools", "Electronics"};
    private final String[] conditionsArray = {"Good", "Damaged", "Expired"};
    private final ArrayList<String> locationNamesList = new ArrayList<>();
    private final ArrayList<String> filterLocationsList = new ArrayList<>();

    private ArrayAdapter<String> locAdapter;
    private ArrayAdapter<String> filterAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_items);

        // Setup Bottom Navigation Bar & Header
        BottomNavHelper.setup(this, R.id.nav_items);
        HeaderHelper.setup(this);

        // Initialize UI components
        etItemName = findViewById(R.id.etItemName);
        etItemQuantity = findViewById(R.id.etItemQuantity);
        spCategory = findViewById(R.id.spCategory);
        spLocation = findViewById(R.id.spLocation);
        spCondition = findViewById(R.id.spCondition);
        etExpiryDate = findViewById(R.id.etExpiryDate);
        btnSaveItem = findViewById(R.id.btnSaveItem);
        spFilterLocation = findViewById(R.id.spFilterLocation);
        lvItems = findViewById(R.id.lvItems);

        // Populate Category Spinner
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categoriesArray);
        spCategory.setAdapter(catAdapter);

        // Load Condition options into Condition Spinner
        ArrayAdapter<String> condAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, conditionsArray);
        spCondition.setAdapter(condAdapter);

        // Location spinners adapters
        locAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, locationNamesList);
        spLocation.setAdapter(locAdapter);

        filterAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, filterLocationsList);
        spFilterLocation.setAdapter(filterAdapter);

        // Update location dropdowns
        updateLocationSpinners();

        // Check if filtered location was passed from Locations screen
        checkFilterIntentExtra();

        // Custom adapter for ListView
        itemAdapter = new ItemAdapter(this, displayList);
        lvItems.setAdapter(itemAdapter);

        // Real-time Firestore Sync
        DataManager.initFirestoreSync(this);
        updateDisplayList();

        // DatePickerDialog for Expiration Date
        etExpiryDate.setOnClickListener(v -> showDatePicker());

        // Filter Spinner selection listener
        spFilterLocation.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateDisplayList();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Click listener on item to populate form for updating
        lvItems.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= displayList.size()) return;
            itemBeingUpdated = displayList.get(position);

            etItemName.setText(itemBeingUpdated.getName());
            etItemQuantity.setText(String.valueOf(itemBeingUpdated.getQuantity()));
            etExpiryDate.setText(itemBeingUpdated.getExpiryDate());

            for (int i = 0; i < categoriesArray.length; i++) {
                if (categoriesArray[i].equalsIgnoreCase(itemBeingUpdated.getCategory())) {
                    spCategory.setSelection(i);
                    break;
                }
            }

            for (int i = 0; i < locationNamesList.size(); i++) {
                if (locationNamesList.get(i).equalsIgnoreCase(itemBeingUpdated.getLocation())) {
                    spLocation.setSelection(i);
                    break;
                }
            }

            for (int i = 0; i < conditionsArray.length; i++) {
                if (conditionsArray[i].equalsIgnoreCase(itemBeingUpdated.getCondition())) {
                    spCondition.setSelection(i);
                    break;
                }
            }

            btnSaveItem.setText("Update Item");
            Toast.makeText(ItemsActivity.this, "Editing item: " + itemBeingUpdated.getName(), Toast.LENGTH_SHORT).show();
        });

        // Save / Update Item button click listener
        btnSaveItem.setOnClickListener(v -> {
            String name = etItemName.getText().toString().trim();
            String qtyStr = etItemQuantity.getText().toString().trim();
            String category = spCategory.getSelectedItem() != null ? spCategory.getSelectedItem().toString() : "General";
            String location = spLocation.getSelectedItem() != null ? spLocation.getSelectedItem().toString() : "Main Closet";
            String condition = spCondition.getSelectedItem() != null ? spCondition.getSelectedItem().toString() : "Good";
            String expiry = etExpiryDate.getText().toString().trim();

            if (name.isEmpty() || qtyStr.isEmpty() || expiry.isEmpty()) {
                Toast.makeText(ItemsActivity.this, getString(R.string.toast_fill_fields), Toast.LENGTH_SHORT).show();
            } else {
                int qty = Integer.parseInt(qtyStr);
                if (itemBeingUpdated != null) {
                    DataManager.updateItem(itemBeingUpdated, name, category, qty, location, expiry, condition);
                    itemBeingUpdated = null;
                    btnSaveItem.setText(R.string.btn_save_item);
                    Toast.makeText(ItemsActivity.this, "Item updated successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Item newItem = new Item(name, category, qty, location, expiry, condition);
                    DataManager.addItem(newItem);
                    Toast.makeText(ItemsActivity.this, getString(R.string.toast_item_added), Toast.LENGTH_SHORT).show();
                }

                etItemName.setText("");
                etItemQuantity.setText("");
                etExpiryDate.setText("");
            }
        });

        // Long click listener on ListView rows for item deletion from Firestore
        lvItems.setOnItemLongClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= displayList.size()) return true;
            Item selectedItem = displayList.get(position);

            new AlertDialog.Builder(ItemsActivity.this)
                    .setTitle(R.string.dialog_delete_title)
                    .setMessage(R.string.dialog_delete_msg)
                    .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                        DataManager.deleteItem(selectedItem);
                        Toast.makeText(ItemsActivity.this, getString(R.string.toast_item_deleted), Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(R.string.btn_cancel, null)
                    .show();
            return true;
        });
    }

    private void checkFilterIntentExtra() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("FILTER_LOCATION")) {
            String filterLoc = intent.getStringExtra("FILTER_LOCATION");
            if (filterLoc != null) {
                for (int i = 0; i < filterLocationsList.size(); i++) {
                    if (filterLocationsList.get(i).equalsIgnoreCase(filterLoc)) {
                        spFilterLocation.setSelection(i);
                        break;
                    }
                }
            }
        }
    }

    private void updateLocationSpinners() {
        locationNamesList.clear();
        filterLocationsList.clear();

        filterLocationsList.add("All Locations");
        for (Location loc : DataManager.getLocations()) {
            locationNamesList.add(loc.getName());
            filterLocationsList.add(loc.getName());
        }

        locAdapter.notifyDataSetChanged();
        filterAdapter.notifyDataSetChanged();
    }

    private void updateDisplayList() {
        displayList.clear();
        String selectedFilter = spFilterLocation.getSelectedItem() != null ? spFilterLocation.getSelectedItem().toString() : "All Locations";

        for (Item item : DataManager.getItems()) {
            if ("All Locations".equals(selectedFilter) || selectedFilter.equalsIgnoreCase(item.getLocation())) {
                displayList.add(item);
            }
        }

        if (itemAdapter != null) {
            itemAdapter.notifyDataSetChanged();
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year1, month1, dayOfMonth) -> {
            String formattedDate = String.format(Locale.getDefault(), "%d-%02d-%02d", year1, month1 + 1, dayOfMonth);
            etExpiryDate.setText(formattedDate);
        }, year, month, day);
        datePickerDialog.show();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        BottomNavHelper.syncSelection(this, R.id.nav_items);
        checkFilterIntentExtra();
    }

    @Override
    public void onDataChanged() {
        updateLocationSpinners();
        updateDisplayList();
    }

    @Override
    protected void onResume() {
        super.onResume();
        DataManager.addDataChangeListener(this);
        BottomNavHelper.syncSelection(this, R.id.nav_items);
        HeaderHelper.setup(this);
        updateLocationSpinners();
        updateDisplayList();
    }

    @Override
    protected void onPause() {
        super.onPause();
        DataManager.removeDataChangeListener(this);
    }
}
