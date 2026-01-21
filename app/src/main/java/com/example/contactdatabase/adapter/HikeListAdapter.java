package com.example.contactdatabase.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;

import com.example.contactdatabase.Model.Hike;
import com.example.contactdatabase.R;
import com.example.contactdatabase.activity.AddHikeActivity;
import com.example.contactdatabase.activity.HikeDetailActivity;
import com.example.contactdatabase.database.DatabaseHelper;

import java.util.List;

public class HikeListAdapter extends BaseAdapter {
    private final Context context;
    private final List<Hike> hikes;
    private final DatabaseHelper db;
    private final Runnable refreshCallback;

    public HikeListAdapter(Context context, List<Hike> hikes, DatabaseHelper db, Runnable refreshCallback) {
        this.context = context;
        this.hikes = hikes;
        this.db = db;
        this.refreshCallback = refreshCallback;
    }

    @Override
    public int getCount() {
        return hikes.size();
    }

    @Override
    public Object getItem(int position) {
        return hikes.get(position);
    }

    @Override
    public long getItemId(int position) {
        return hikes.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_hike, parent, false);
            holder = new ViewHolder();

            holder.tvName = convertView.findViewById(R.id.tvName);
            holder.tvLocation = convertView.findViewById(R.id.tvLocation);
            holder.tvDate = convertView.findViewById(R.id.tvDate);
            holder.tvLength = convertView.findViewById(R.id.tvLength);
            holder.tvDifficulty = convertView.findViewById(R.id.tvDifficulty);
            holder.btnView = convertView.findViewById(R.id.btnView);
            holder.btnEdit = convertView.findViewById(R.id.btnEdit);
            holder.btnDelete = convertView.findViewById(R.id.btnDelete);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Hike hike = hikes.get(position);

        holder.tvName.setText(hike.getName());
        holder.tvLocation.setText("📍 " + hike.getLocation());
        holder.tvDate.setText("📅 " + hike.getDate());
        holder.tvLength.setText("📏 " + (hike.getLength() == null || hike.getLength().isEmpty() ? "N/A" : hike.getLength() + " km"));
        holder.tvDifficulty.setText("💪 " + hike.getDifficulty());

        // Button actions
        holder.btnView.setOnClickListener(v -> {
            Intent i = new Intent(context, HikeDetailActivity.class);
            i.putExtra("hikeId", hike.getId());
            context.startActivity(i);
        });

        holder.btnEdit.setOnClickListener(v -> {
            Intent i = new Intent(context, AddHikeActivity.class);
            i.putExtra("hikeId", hike.getId());
            context.startActivity(i);
        });

        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Confirm Delete")
                    .setMessage("Are you sure to delete this hike?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        db.deleteHike(hike.getId());
                        Toast.makeText(context, "Deleted " + hike.getName(), Toast.LENGTH_SHORT).show();
                        refreshCallback.run();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        return convertView;
    }

    static class ViewHolder {
        TextView tvName, tvLocation, tvDate, tvLength, tvDifficulty;
        Button btnView, btnEdit, btnDelete;
    }
}
