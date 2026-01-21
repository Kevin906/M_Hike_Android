package com.example.contactdatabase.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.contactdatabase.Model.Hike;
import com.example.contactdatabase.R;
import com.example.contactdatabase.adapter.HikeListAdapter;
import com.example.contactdatabase.database.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class SearchHikeActivity extends AppCompatActivity {

    EditText etSearchHike;
    Button btnSearchHike;
    ListView lvSearchResults;
    Spinner spDifficultyFilter;
    LinearLayout navHikes, navSearch;

    DatabaseHelper db;
    List<Hike> hikeList;
    HikeListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_hike);

        db = new DatabaseHelper(this);

        // View
        etSearchHike = findViewById(R.id.etSearchHike);
        btnSearchHike = findViewById(R.id.btnSearchHike);
        lvSearchResults = findViewById(R.id.lvSearchResults);
        spDifficultyFilter = findViewById(R.id.spDifficultyFilter);
        navHikes = findViewById(R.id.navHikes);
        navSearch = findViewById(R.id.navSearch);

        // Setup Adapter
        hikeList = new ArrayList<>();
        adapter = new HikeListAdapter(this, hikeList, db, this::refreshSearchResults);
        lvSearchResults.setAdapter(adapter);

        // Search Button
        btnSearchHike.setOnClickListener(v -> searchHike());

        // Search RealTime
        etSearchHike.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchHike();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        spDifficultyFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                searchHike();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // ==== Bottom navigation ====
        navHikes.setOnClickListener(v -> {
            Intent intent = new Intent(SearchHikeActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });

        navSearch.setOnClickListener(v ->
                Toast.makeText(this, "You are already on Search", Toast.LENGTH_SHORT).show()
        );
    }

    // Search
    private void searchHike() {
        String keyword = etSearchHike.getText().toString().trim();
        String difficulty = spDifficultyFilter.getSelectedItem().toString();

        List<Hike> allResults = db.searchHikes(keyword);
        List<Hike> filtered = new ArrayList<>();

        for (Hike h : allResults) {
            boolean match = true;

            if (!difficulty.equals("All")) {
                String diff = h.getDifficulty();
                if (diff == null || !diff.equalsIgnoreCase(difficulty)) {
                    match = false;
                }
            }

            if (match) filtered.add(h);
        }

        hikeList.clear();
        hikeList.addAll(filtered);
        adapter.notifyDataSetChanged();

        if (filtered.isEmpty()) {
            Toast.makeText(this, "No hikes found", Toast.LENGTH_SHORT).show();
        }
    }

    // Callback refresh
    private void refreshSearchResults() {
        searchHike();
    }
}
