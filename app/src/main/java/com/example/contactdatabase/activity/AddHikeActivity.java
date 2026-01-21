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

public class AddHikeActivity extends AppCompatActivity {

    private EditText etName, etLocation, etDate, etLength, etDescription, etEstTime, etContact;
    private SeekBar sbDifficulty;
    private RadioGroup rgParking;
    private Button btnSave, btnCancel;
    private DatabaseHelper db;
    private int year, month, day;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_hike);

        db = new DatabaseHelper(this);

        // Back Button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            getSupportActionBar().setDisplayShowHomeEnabled(false);
        }

        //view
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

        // default date
        Calendar c = Calendar.getInstance();
        year = c.get(Calendar.YEAR);
        month = c.get(Calendar.MONTH);
        day = c.get(Calendar.DAY_OF_MONTH);
        updateDateField();

        // date choosing
        etDate.setOnClickListener(v -> {
            DatePickerDialog dp = new DatePickerDialog(
                    AddHikeActivity.this,
                    (view, y, m, d) -> {
                        year = y;
                        month = m;
                        day = d;
                        updateDateField();
                    },
                    year, month, day
            );
            dp.show();
        });

        // Save
        btnSave.setOnClickListener(v -> {
            if (!validate()) return;

            String name = etName.getText().toString().trim();
            String location = etLocation.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            int selected = rgParking.getCheckedRadioButtonId();
            String parking = selected == R.id.rbYes ? "Yes" : "No";
            String length = etLength.getText().toString().trim();
            // Take difficulty from SeekBar
            int difficultyValue = sbDifficulty.getProgress();
            String difficulty = String.valueOf(difficultyValue);
            String desc = etDescription.getText().toString().trim();
            String estTime = etEstTime.getText().toString().trim();
            String contact = etContact.getText().toString().trim();

            // confirm
            String summary = "Name: " + name +
                    "\nLocation: " + location +
                    "\nDate: " + date +
                    "\nParking: " + parking +
                    "\nLength: " + length +
                    "\nDifficulty: " + difficulty +
                    "\nEst time: " + estTime +
                    "\nContact: " + contact +
                    (TextUtils.isEmpty(desc) ? "" : ("\nDescription: " + desc));

            new AlertDialog.Builder(this)
                    .setTitle("Confirm hike details")
                    .setMessage(summary)
                    .setPositiveButton("Confirm", (dialog, which) -> {
                        Hike h = new Hike();
                        h.setName(name);
                        h.setLocation(location);
                        h.setDate(date);
                        h.setParking(parking);
                        h.setLength(length);
                        h.setDifficulty(difficulty);
                        h.setDescription(desc);
                        h.setEstTime(estTime);
                        h.setContactPhone(contact);

                        long id = db.insertHike(h);
                        if (id > 0) {
                            Toast.makeText(this, "Hike saved successfully", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(this, "Error saving hike", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Edit", null)
                    .show();
        });
        // cancel
        btnCancel.setOnClickListener(v -> finish());
    }

    private void updateDateField() {
        etDate.setText(String.format("%04d-%02d-%02d", year, month + 1, day));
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
