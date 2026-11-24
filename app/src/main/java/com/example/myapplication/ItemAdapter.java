package com.example.myapplication;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;

import java.util.ArrayList;

// Custom BaseAdapter to display Item objects in a ListView with Firestore updates
public class ItemAdapter extends BaseAdapter {

    private Context context;
    private ArrayList<Item> itemList;

    public ItemAdapter(Context context, ArrayList<Item> itemList) {
        this.context = context;
        this.itemList = itemList;
    }

    @Override
    public int getCount() {
        return itemList.size();
    }

    @Override
    public Object getItem(int position) {
        return itemList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_row, parent, false);
        }

        final Item item = itemList.get(position);

        TextView tvItemName = convertView.findViewById(R.id.tvItemName);
        TextView tvItemLocationExpiry = convertView.findViewById(R.id.tvItemLocationExpiry);
        TextView tvItemCondition = convertView.findViewById(R.id.tvItemCondition);
        TextView tvItemQuantity = convertView.findViewById(R.id.tvItemQuantity);
        Button btnPlus = convertView.findViewById(R.id.btnPlus);
        Button btnMinus = convertView.findViewById(R.id.btnMinus);

        // Display Name and Category
        tvItemName.setText(item.getName());
        tvItemLocationExpiry.setText("[" + item.getCategory() + "] Loc: " + item.getLocation() + " | Exp: " + item.getExpiryDate());
        tvItemCondition.setText(item.getCondition());
        tvItemQuantity.setText(String.valueOf(item.getQuantity()));

        // Style condition pill badge dynamically
        if ("Good".equalsIgnoreCase(item.getCondition())) {
            tvItemCondition.setBackgroundResource(R.drawable.badge_good);
            tvItemCondition.setTextColor(Color.parseColor("#2E7D32"));
        } else if ("Damaged".equalsIgnoreCase(item.getCondition())) {
            tvItemCondition.setBackgroundResource(R.drawable.badge_warning);
            tvItemCondition.setTextColor(Color.parseColor("#E65100"));
        } else {
            tvItemCondition.setBackgroundResource(R.drawable.badge_danger);
            tvItemCondition.setTextColor(Color.parseColor("#C62828"));
        }

        // Increase quantity button click listener -> update Firestore
        btnPlus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int newQty = item.getQuantity() + 1;
                DataManager.updateItemQuantity(item, newQty);
                notifyDataSetChanged();
            }
        });

        // Decrease quantity button click listener -> update Firestore
        btnMinus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (item.getQuantity() > 0) {
                    int newQty = item.getQuantity() - 1;
                    DataManager.updateItemQuantity(item, newQty);
                    notifyDataSetChanged();
                }
            }
        });

        return convertView;
    }
}
