package com.example.myapplication;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;

// Custom BaseAdapter to display Alert objects in a ListView
public class AlertAdapter extends BaseAdapter {

    private Context context;
    private ArrayList<Alert> alertList;

    public AlertAdapter(Context context, ArrayList<Alert> alertList) {
        this.context = context;
        this.alertList = alertList;
    }

    @Override
    public int getCount() {
        return alertList.size();
    }

    @Override
    public Object getItem(int position) {
        return alertList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    // Creates and returns the view for each row in the ListView
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.alert_row, parent, false);
        }

        // Get current alert
        Alert alert = alertList.get(position);

        // Find views
        TextView tvAlertMessage = convertView.findViewById(R.id.tvAlertMessage);
        TextView tvAlertType = convertView.findViewById(R.id.tvAlertType);
        TextView tvAlertDetails = convertView.findViewById(R.id.tvAlertDetails);

        // Set data
        tvAlertMessage.setText(alert.getMessage());
        tvAlertType.setText(alert.getType() != null ? alert.getType() : "Warning");
        tvAlertDetails.setText("Loc: " + alert.getLocation() + " | Time: " + alert.getTimestamp());

        // Style type badge dynamically based on alert type
        String type = alert.getType();
        if ("Humidity".equalsIgnoreCase(type)) {
            tvAlertType.setBackgroundResource(R.drawable.badge_warning);
            tvAlertType.setTextColor(Color.parseColor("#E65100"));
        } else if ("Expiration".equalsIgnoreCase(type)) {
            tvAlertType.setBackgroundResource(R.drawable.badge_danger);
            tvAlertType.setTextColor(Color.parseColor("#B71C1C"));
        } else {
            tvAlertType.setBackgroundResource(R.drawable.badge_danger);
            tvAlertType.setTextColor(Color.parseColor("#C62828"));
        }

        return convertView;
    }
}
