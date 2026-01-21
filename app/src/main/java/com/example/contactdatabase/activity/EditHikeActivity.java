package com.example.contactdatabase.activity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.contactdatabase.Model.Hike;
import com.example.contactdatabase.R;
import com.example.contactdatabase.database.DatabaseHelper;

import java.util.Calendar;

public class EditHikeActivity extends AppCompatActivity {

    EditText etName, etLocation, etDate, etLength, etDescription, etEstTime, etContact;
    SeekBar sbDifficulty;
    TextView tvDifficultyLabel;
    RadioGroup rgParking;
    Button btnSave, btnCancel;
    DatabaseHelper db;
    int year, month, day;
    long hikeId;
    Hike loadHike;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_hike);

        db = new DatabaseHelper(this);

        // view
        etName = findViewById(R.id.etName);
        etLocation = findViewById(R.id.etLocation);
        etDate = findViewById(R.id.etDate);
        etLength = findViewById(R.id.etLength);
        sbDifficulty = findViewById(R.id.etDifficulty); // SeekBar
        etDescription = findViewById(R.id.etDescription);
        etEstTime = findViewById(R.id.etEstTime);
        etContact = findViewById(R.id.etContact);
        rgParking = findViewById(R.id.rgParking);
        btnSave = findViewById(R.id.btnSaveHike);
        btnCancel = findViewById(R.id.btnCancelHike);

        // difficulty tag
        tvDifficultyLabel = new TextView(this);
        tvDifficultyLabel.setText("Medium");
        ((LinearLayout) sbDifficulty.getParent()).addView(tvDifficultyLabel);

        // Load data
        hikeId = getIntent().getLongExtra("hikeId", -1);
        if (hikeId == -1) {
            finish();
            return;
        }
        loadHike = db.getHike(hikeId);
        if (loadHike == null) {
            finish();
            return;
        }

        // Populate fields
        etName.setText(loadHike.getName());
        etLocation.setText(loadHike.getLocation());
        etDate.setText(loadHike.getDate());
        etLength.setText(loadHike.getLength());
        etDescription.setText(loadHike.getDescription());
        etEstTime.setText(loadHike.getEstTime());
        etContact.setText(loadHike.getContactPhone());
        if ("Yes".equals(loadHike.getParking())) {
            rgParking.check(R.id.rbYes);
        } else {
            rgParking.check(R.id.rbNo);
        }

        // Set difficulty SeekBar based on saved text
        String diff = loadHike.getDifficulty();
        if ("Easy".equalsIgnoreCase(diff)) sbDifficulty.setProgress(0);
        else if ("Medium".equalsIgnoreCase(diff)) sbDifficulty.setProgress(1);
        else sbDifficulty.setProgress(2);
        updateDifficultyLabel(sbDifficulty.getProgress());

        // Listener change difficulty
        sbDifficulty.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateDifficultyLabel(progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Parse date
        try {
            String[] parts = loadHike.getDate().split("-");
            year = Integer.parseInt(parts[0]);
            month = Integer.parseInt(parts[1]) - 1;
            day = Integer.parseInt(parts[2]);
        } catch (Exception e) {
            Calendar c = Calendar.getInstance();
            year = c.get(Calendar.YEAR);
            month = c.get(Calendar.MONTH);
            day = c.get(Calendar.DAY_OF_MONTH);
        }

        // Date picker
        etDate.setOnClickListener(v -> {
            DatePickerDialog dp = new DatePickerDialog(EditHikeActivity.this, (view, y, m, d) -> {
                year = y;
                month = m;
                day = d;
                etDate.setText(String.format("%04d-%02d-%02d", year, month + 1, day));
            }, year, month, day);
            dp.show();
        });

        // Save changes
        btnSave.setOnClickListener(v -> {
            if (!validate()) return;

            String name = etName.getText().toString().trim();
            String location = etLocation.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            int selected = rgParking.getCheckedRadioButtonId();
            String parking = selected == R.id.rbYes ? "Yes" : "No";
            String length = etLength.getText().toString().trim();
            String difficulty = getDifficultyText(sbDifficulty.getProgress());
            String desc = etDescription.getText().toString().trim();
            String estTime = etEstTime.getText().toString().trim();
            String contact = etContact.getText().toString().trim();

            String summary = "Name: " + name +
                    "\nLocation: " + location +
                    "\nDate: " + date +
                    "\nParking: " + parking +
                    "\nLength: " + length +
                    "\nDifficulty: " + difficulty;

            new AlertDialog.Builder(this)
                    .setTitle("Confirm changes")
                    .setMessage(summary)
                    .setPositiveButton("Confirm", (dialog, which) -> {
                        loadHike.setName(name);
                        loadHike.setLocation(location);
                        loadHike.setDate(date);
                        loadHike.setParking(parking);
                        loadHike.setLength(length);
                        loadHike.setDifficulty(difficulty);
                        loadHike.setDescription(desc);
                        loadHike.setEstTime(estTime);
                        loadHike.setContactPhone(contact);
                        db.updateHike(loadHike);
                        Toast.makeText(EditHikeActivity.this, "Updated", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton("Edit", null)
                    .show();
        });

        btnCancel.setOnClickListener(v -> finish());
    }

    private void updateDifficultyLabel(int progress) {
        String label = getDifficultyText(progress);
        tvDifficultyLabel.setText(label);
    }

    private String getDifficultyText(int progress) {
        switch (progress) {
            case 0:
                return "Easy";
            case 1:
                return "Medium";
            case 2:
                return "Hard";
            default:
                return "Medium";
        }
    }

    private boolean validate() {
        boolean ok = true;
        if (TextUtils.isEmpty(etName.getText().toString().trim())) {
            etName.setError("Required");
            ok = false;
        }
        if (TextUtils.isEmpty(etLocation.getText().toString().trim())) {
            etLocation.setError("Required");
            ok = false;
        }
        if (TextUtils.isEmpty(etDate.getText().toString().trim())) {
            etDate.setError("Required");
            ok = false;
        }
        if (rgParking.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Choose parking Yes or No", Toast.LENGTH_SHORT).show();
            ok = false;
        }
        if (TextUtils.isEmpty(etLength.getText().toString().trim())) {
            etLength.setError("Required");
            ok = false;
        }
        return ok;
    }
}
