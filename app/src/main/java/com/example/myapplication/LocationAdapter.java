package com.example.myapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;

// Custom BaseAdapter to display Location objects in a ListView with real-time item counts
public class LocationAdapter extends BaseAdapter {

    private Context context;
    private ArrayList<Location> locationList;

    public LocationAdapter(Context context, ArrayList<Location> locationList) {
        this.context = context;
        this.locationList = locationList;
    }

    @Override
    public int getCount() {
        return locationList.size();
    }

    @Override
    public Object getItem(int position) {
        return locationList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    // Creates and returns the view for each row in the ListView
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.location_row, parent, false);
        }

        // Get current location item
        Location location = locationList.get(position);

        // Find views
        TextView tvLocationName = convertView.findViewById(R.id.tvLocationName);
        TextView tvLocationItemCount = convertView.findViewById(R.id.tvLocationItemCount);

        // Set data with dynamic item count calculation from DataManager
        tvLocationName.setText(location.getName());
        int itemCount = DataManager.getItemCountForLocation(location.getName());
        tvLocationItemCount.setText("Items stored: " + itemCount);

        return convertView;
    }
}
