package com.example.contactdatabase.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.contactdatabase.Model.Hike;
import com.example.contactdatabase.R;
import com.example.contactdatabase.database.DatabaseHelper;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private LinearLayout containerHikes;
    private ImageView icAdd;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        LinearLayout navHikes = findViewById(R.id.navHikes);
        LinearLayout navSearch = findViewById(R.id.navSearch);
        containerHikes = findViewById(R.id.containerHikes);
        icAdd = findViewById(R.id.ic_add);
        db = new DatabaseHelper(this);

        navHikes.setOnClickListener(v -> {
            Toast.makeText(this, "You are already on Hikes", Toast.LENGTH_SHORT).show();
        });

        navSearch.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SearchHikeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            overridePendingTransition(0, 0); // tắt animation chuyển trang
        });

        icAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddHikeActivity.class);
            startActivity(intent);
        });

        loadHikes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHikes();
    }

    private void loadHikes() {
        List<Hike> hikes = db.getAllHikes();
        containerHikes.removeAllViews();

        for (Hike hike : hikes) {
            View item = getLayoutInflater().inflate(R.layout.item_hike, containerHikes, false);

            TextView tvName = item.findViewById(R.id.tvName);
            TextView tvLocation = item.findViewById(R.id.tvLocation);
            TextView tvDate = item.findViewById(R.id.tvDate);
            TextView tvLength = item.findViewById(R.id.tvLength);
            TextView tvDifficulty = item.findViewById(R.id.tvDifficulty);
            Button btnView = item.findViewById(R.id.btnView);
            Button btnEdit = item.findViewById(R.id.btnEdit);
            Button btnDelete = item.findViewById(R.id.btnDelete);
            Button btnResetData = findViewById(R.id.btnResetData);

            tvName.setText(hike.getName());
            tvLocation.setText(hike.getLocation());
            tvDate.setText(hike.getDate());
            tvLength.setText(hike.getLength());
            tvDifficulty.setText(hike.getDifficulty());

            // View
            btnView.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, HikeDetailActivity.class);
                intent.putExtra("hikeId", hike.getId());
                startActivity(intent);
            });

            // Edit hike
            btnEdit.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, EditHikeActivity.class);
                intent.putExtra("hikeId", hike.getId());
                startActivity(intent);
            });

            //Reset Data
            btnResetData.setOnClickListener(v -> {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Confirm Reset")
                        .setMessage("This will delete ALL hikes and observations. Are you sure?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            DatabaseHelper db = new DatabaseHelper(MainActivity.this);
                            db.resetAllData();
                            Toast.makeText(MainActivity.this, "All data has been reset.", Toast.LENGTH_SHORT).show();
                            loadHikes();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });

            // Delete hike
            btnDelete.setOnClickListener(v -> {
                db.deleteHike(hike.getId());
                loadHikes();
            });

            containerHikes.addView(item);
        }
    }
}
