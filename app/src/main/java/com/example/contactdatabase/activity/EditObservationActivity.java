package com.example.contactdatabase.activity;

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

public class EditObservationActivity extends AppCompatActivity {

        EditText etObservation, etTime, etComments;
        Button btnSave, btnCancel;
        DatabaseHelper db;
        long obsId;
        Observation o;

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

        obsId = getIntent().getLongExtra("obsId", -1);
        if (obsId == -1) finish();

        o = db.getObservation(obsId);
        if (o == null) finish();

        etObservation.setText(o.getObservation());
        etTime.setText(o.getObsTime());
        etComments.setText(o.getComments());

        etTime.setOnClickListener(v -> {
        });

        btnSave.setOnClickListener(v -> {
            if (TextUtils.isEmpty(etObservation.getText().toString().trim())) {
                etObservation.setError("Required");
                return;
            }
            o.setObservation(etObservation.getText().toString().trim());
            o.setObsTime(etTime.getText().toString().trim());
            o.setComments(etComments.getText().toString().trim());
            db.updateObservation(o);
            Toast.makeText(this, "Observation updated", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnCancel.setOnClickListener(v -> finish());
    }
}
