package com.shamir.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText editUnits;
    private SeekBar seekRebate;
    private TextView textRebateLabel, textSummary, textTotal, textFinal;
    private Button btnSave;
    private DatabaseHelper db;

    // Values from the last calculation (used by the SAVE button)
    private String lastMonth;
    private int lastUnits, lastRebate;
    private double lastTotal, lastFinal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        // Title bar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        db = new DatabaseHelper(this);
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUnits = findViewById(R.id.editUnits);
        seekRebate = findViewById(R.id.seekRebate);
        textRebateLabel = findViewById(R.id.textRebateLabel);
        textSummary = findViewById(R.id.textSummary);
        textTotal = findViewById(R.id.textTotal);
        textFinal = findViewById(R.id.textFinal);
        Button btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        Button btnHistory = findViewById(R.id.btnHistory);
        Button btnAbout = findViewById(R.id.btnAbout);
        // Show the rebate % while the user slides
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
        btnCalculate.setOnClickListener(v -> calculate());
        btnSave.setOnClickListener(v -> saveRecord());
        btnHistory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HistoryActivity.class)));
        btnAbout.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AboutActivity.class)));
    }
    private void calculate() {
        String unitsText = editUnits.getText().toString().trim();
        // Error 1: empty input
        if (unitsText.isEmpty()) {
            editUnits.setError("Please enter the electricity units used");
            editUnits.requestFocus();
            return;
        }
        // Error 2: not a valid number
        int units;
        try {
            units = Integer.parseInt(unitsText);
        } catch (NumberFormatException e) {
            editUnits.setError("Please enter a whole number");
            editUnits.requestFocus();
            return;
        }
        // Error 3: out of range
        if (units < 1 || units > 1000) {
            editUnits.setError("Units must be between 1 and 1000 kWh");
            editUnits.requestFocus();
            return;
        }
        lastMonth = spinnerMonth.getSelectedItem().toString();
        lastUnits = units;
        lastRebate = seekRebate.getProgress();
        lastTotal = BillCalculator.calculateTotal(units);
        lastFinal = BillCalculator.calculateFinal(lastTotal, lastRebate);

        // Show the result on the same page
        textSummary.setText(lastMonth + "  |  " + lastUnits + " kWh  |  "
                + lastRebate + "% rebate");
        textTotal.setText("Total Charges: " + BillCalculator.formatRM(lastTotal));
        textFinal.setText("Final Cost: " + BillCalculator.formatRM(lastFinal));

        btnSave.setEnabled(true);
        Toast.makeText(this, "Done! Press SAVE TO HISTORY to keep this record.",
                Toast.LENGTH_SHORT).show();
    }

    private void saveRecord() {
        long id = db.insertBill(lastMonth, lastUnits, lastTotal, lastRebate, lastFinal);

        if (id == -1) {
            Toast.makeText(this, "Failed to save. Please try again.",
                    Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Saved bill for " + lastMonth,
                    Toast.LENGTH_SHORT).show();
            btnSave.setEnabled(false); // prevent saving the same result twice
        }
    }
}