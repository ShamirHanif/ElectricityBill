package com.shamir.electricitybill;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

public class DetailActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText editUnits;
    private SeekBar seekRebate;
    private TextView textRebateLabel, textTotal, textFinal;
    private DatabaseHelper db;
    private Bill bill;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        db = new DatabaseHelper(this);
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUnits = findViewById(R.id.editUnits);
        seekRebate = findViewById(R.id.seekRebate);
        textRebateLabel = findViewById(R.id.textRebateLabel);
        textTotal = findViewById(R.id.textTotal);
        textFinal = findViewById(R.id.textFinal);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);
        // Get the id sent from HistoryActivity
        int billId = getIntent().getIntExtra("bill_id", -1);
        bill = db.getBill(billId);
        if (bill == null) {
            Toast.makeText(this, "Record not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        showBill();
        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textRebateLabel.setText("Rebate: " + progress + "%");
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });
        btnUpdate.setOnClickListener(v -> updateBill());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }
    // Put the saved values into the views
    private void showBill() {
        String[] months = getResources().getStringArray(R.array.months);
        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(bill.getMonth())) {
                spinnerMonth.setSelection(i);
                break;
            }
        }
        editUnits.setText(String.valueOf(bill.getUnits()));
        seekRebate.setProgress(bill.getRebate());
        textRebateLabel.setText("Rebate: " + bill.getRebate() + "%");
        textTotal.setText("Total Charges: " + BillCalculator.formatRM(bill.getTotalCharges()));
        textFinal.setText("Final Cost: " + BillCalculator.formatRM(bill.getFinalCost()));
    }
    private void updateBill() {
        String unitsText = editUnits.getText().toString().trim();
        if (unitsText.isEmpty()) {
            editUnits.setError("Please enter the electricity units used");
            editUnits.requestFocus();
            return;
        }
        int units;
        try {
            units = Integer.parseInt(unitsText);
        } catch (NumberFormatException e) {
            editUnits.setError("Please enter a whole number");
            editUnits.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {
            editUnits.setError("Units must be between 1 and 1000 kWh");
            editUnits.requestFocus();
            return;
        }

        int rebate = seekRebate.getProgress();
        double total = BillCalculator.calculateTotal(units);
        double finalCost = BillCalculator.calculateFinal(total, rebate);

        bill.setMonth(spinnerMonth.getSelectedItem().toString());
        bill.setUnits(units);
        bill.setRebate(rebate);
        bill.setTotalCharges(total);
        bill.setFinalCost(finalCost);

        if (db.updateBill(bill) > 0) {
            showBill(); // show the recalculated values
            Toast.makeText(this, "Record updated", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        }
    }

    // Ask first before deleting
    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Delete the bill for " + bill.getMonth()
                        + "? This cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.deleteBill(bill.getId());
                    Toast.makeText(this, "Record deleted", Toast.LENGTH_SHORT).show();
                    finish(); // back to the list
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}