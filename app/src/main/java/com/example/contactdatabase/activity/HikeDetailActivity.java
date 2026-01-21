package com.example.contactdatabase.activity;


import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.contactdatabase.Model.Hike;
import com.example.contactdatabase.Model.Observation;
import com.example.contactdatabase.R;
import com.example.contactdatabase.adapter.ObservationAdapter;
import com.example.contactdatabase.database.DatabaseHelper;

import java.util.List;

public class HikeDetailActivity extends AppCompatActivity {

    TextView tvName, tvLocation, tvDate, tvParking, tvLength, tvDifficulty, tvDescription, tvEstTime, tvContact;
    ListView lvObs;
    Button btnAddObs, btnEditHike, btnDeleteHike;
    DatabaseHelper db;
    long hikeId;
    Hike currentHike;
    ObservationAdapter obsAdapter;
    List<Observation> obsList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hike_detail);

        db = new DatabaseHelper(this);

        tvName = findViewById(R.id.tvName);
        tvLocation = findViewById(R.id.tvLocation);
        tvDate = findViewById(R.id.tvDate);
        tvParking = findViewById(R.id.tvParking);
        tvLength = findViewById(R.id.tvLength);
        tvDifficulty = findViewById(R.id.tvDifficulty);
        tvDescription = findViewById(R.id.tvDescription);
        tvEstTime = findViewById(R.id.tvEstTime);
        tvContact = findViewById(R.id.tvContact);
        lvObs = findViewById(R.id.lvObs);
        btnAddObs = findViewById(R.id.btnAddObs);
        btnEditHike = findViewById(R.id.btnEditHike);
        btnDeleteHike = findViewById(R.id.btnDeleteHike);

        hikeId = getIntent().getLongExtra("hikeId", -1);

        btnAddObs.setOnClickListener(v -> {
            Intent i = new Intent(HikeDetailActivity.this, AddObservationActivity.class);
            i.putExtra("hikeId", hikeId);
            startActivity(i);
        });
        Button btnBackMain = findViewById(R.id.btnBackMain);
        btnBackMain.setOnClickListener(v -> {
            finish(); // back to MainActivity
        });

        btnEditHike.setOnClickListener(v -> {
            Intent i = new Intent(HikeDetailActivity.this, EditHikeActivity.class);
            i.putExtra("hikeId", hikeId);
            startActivity(i);
        });

        btnDeleteHike.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Confirm delete")
                    .setMessage("Delete this hike and its observations?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        db.deleteObservationsForHike(hikeId);
                        db.deleteHike(hikeId);
                        Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        lvObs.setOnItemClickListener((parent, view, position, id) -> {
            Observation o = obsList.get(position);
            // open edit/delete dialog
            showObservationOptions(o);
        });

    }

    private void loadData() {
        currentHike = db.getHike(hikeId);
        if (currentHike == null) {
            Toast.makeText(this, "Hike not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        tvName.setText(currentHike.getName());
        tvLocation.setText(currentHike.getLocation());
        tvDate.setText(currentHike.getDate());
        tvParking.setText(currentHike.getParking());
        tvLength.setText(currentHike.getLength());
        tvDifficulty.setText(currentHike.getDifficulty());
        tvDescription.setText(currentHike.getDescription());
        tvEstTime.setText(currentHike.getEstTime());
        tvContact.setText(currentHike.getContactPhone());
        obsList = db.getObservationsForHike(hikeId);
        obsAdapter = new ObservationAdapter(this, obsList);
        lvObs.setAdapter(obsAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void showObservationOptions(Observation o) {
        String[] options = {"Edit", "Delete"};
        new AlertDialog.Builder(this)
                .setTitle("Observation")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        // edit
                        Intent i = new Intent(HikeDetailActivity.this, EditObservationActivity.class);
                        i.putExtra("obsId", o.getId());
                        startActivity(i);
                    } else {
                        new AlertDialog.Builder(this)
                                .setTitle("Confirm")
                                .setMessage("Delete this observation?")
                                .setPositiveButton("Delete", (d, w) -> {
                                    db.deleteObservation(o.getId());
                                    loadData();
                                })
                                .setNegativeButton("Cancel", null)
                                .show();
                    }
                }).show();
    }
}
