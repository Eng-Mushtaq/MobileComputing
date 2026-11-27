package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.view.MenuItem;

import androidx.annotation.NonNull;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class BottomNavHelper {

    public static void setup(final Activity activity, int selectedItemId) {
        BottomNavigationView bottomNavigationView = activity.findViewById(R.id.bottomNavigation);
        if (bottomNavigationView == null) {
            return;
        }

        bottomNavigationView.setSelectedItemId(selectedItemId);

        bottomNavigationView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == selectedItemId) {
                    return true;
                }

                Intent intent = null;
                if (itemId == R.id.nav_home) {
                    if (!(activity instanceof HomeActivity)) {
                        intent = new Intent(activity, HomeActivity.class);
                    }
                } else if (itemId == R.id.nav_locations) {
                    if (!(activity instanceof LocationsActivity)) {
                        intent = new Intent(activity, LocationsActivity.class);
                    }
                } else if (itemId == R.id.nav_items) {
                    if (!(activity instanceof ItemsActivity)) {
                        intent = new Intent(activity, ItemsActivity.class);
                    }
                } else if (itemId == R.id.nav_monitoring) {
                    if (!(activity instanceof MonitoringActivity)) {
                        intent = new Intent(activity, MonitoringActivity.class);
                    }
                }

                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    activity.startActivity(intent);
                    activity.overridePendingTransition(0, 0);
                    activity.finish();
                    return true;
                }

                return false;
            }
        });
    }

    public static void syncSelection(Activity activity, int selectedItemId) {
        BottomNavigationView bottomNavigationView = activity.findViewById(R.id.bottomNavigation);
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(selectedItemId);
        }
    }
}
