package com.shamir.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    private ListView listBills;
    private DatabaseHelper db;
    private ArrayList<Bill> bills;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // back arrow
        }

        db = new DatabaseHelper(this);
        listBills = findViewById(R.id.listBills);
        TextView textEmpty = findViewById(R.id.textEmpty);
        listBills.setEmptyView(textEmpty); // shown when there is no record

        // Tap a record -> open the detail page and pass its id
        listBills.setOnItemClickListener((parent, view, position, id) -> {
            Bill bill = bills.get(position);
            Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
            intent.putExtra("bill_id", bill.getId());
            startActivity(intent);
        });
    }

    // Reload every time we come back (after edit or delete)
    @Override
    protected void onResume() {
        super.onResume();
        bills = db.getAllBills();
        ArrayAdapter<Bill> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, bills);
        listBills.setAdapter(adapter);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}