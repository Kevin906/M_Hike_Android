package com.example.contactdatabase.activity;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.contactdatabase.Model.Observation;
import com.example.contactdatabase.R;
import com.example.contactdatabase.database.DatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddObservationActivity extends AppCompatActivity {

    EditText etObservation, etTime, etComments;
    Button btnSave, btnCancel;
    DatabaseHelper db;
    long hikeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_observation);

        db = new DatabaseHelper(this);

        etObservation = findViewById(R.id.etObservation);
        etTime = findViewById(R.id.etObsTime);
        etComments = findViewById(R.id.etObsComments);
        btnSave = findViewById(R.id.btnSaveObs);
        btnCancel = findViewById(R.id.btnCancelObs);

        hikeId = getIntent().getLongExtra("hikeId", -1);

        // default current datetime
        Calendar c = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        etTime.setText(sdf.format(c.getTime()));

        etTime.setOnClickListener(v -> {
            // allow change time quickly: pick hour/minute
            int hour = c.get(Calendar.HOUR_OF_DAY);
            int minute = c.get(Calendar.MINUTE);
            new TimePickerDialog(this, (view, h, m) -> {
                Calendar nc = Calendar.getInstance();
                nc.set(Calendar.HOUR_OF_DAY, h);
                nc.set(Calendar.MINUTE, m);
                etTime.setText(sdf.format(nc.getTime()));
            }, hour, minute, true).show();
        });

        btnSave.setOnClickListener(v -> {
            if (TextUtils.isEmpty(etObservation.getText().toString().trim())) {
                etObservation.setError("Required");
                return;
            }
            if (TextUtils.isEmpty(etTime.getText().toString().trim())) {
                etTime.setError("Required");
                return;
            }
            Observation o = new Observation();
            o.setHikeId(hikeId);
            o.setObservation(etObservation.getText().toString().trim());
            o.setObsTime(etTime.getText().toString().trim());
            o.setComments(etComments.getText().toString().trim());
            long id = db.insertObservation(o);
            if (id > 0) {
                Toast.makeText(this, "Observation saved", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Lỗi lưu observation", Toast.LENGTH_SHORT).show();
            }
        });

        btnCancel.setOnClickListener(v -> finish());
    }
}
