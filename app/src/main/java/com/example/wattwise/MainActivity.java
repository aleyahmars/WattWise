package com.example.wattwise;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.widget.TextView;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private DatabaseHelper databaseHelper;
    private EditText etUnits;
    private SeekBar seekBarRebate;
    private TextView tvRebateValue;
    private Button btnCalculate;

    private LinearLayout resultCard;
    private TextView tvTotalCharges;
    private TextView tvFinalCost;

    private int rebatePercentage = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        databaseHelper = new DatabaseHelper(this);

        View navHistory = findViewById(R.id.navHistory);

        navHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        // About navigation
        View navAbout = findViewById(R.id.navAbout);

        navAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });

        initializeViews();

        setupRebateSlider();
        setupCalculateButton();

    }


    private void initializeViews() {

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebateValue = findViewById(R.id.tvRebateValue);
        btnCalculate = findViewById(R.id.btnCalculate);

        resultCard = findViewById(R.id.resultCard);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);

        // Custom Billing Month Spinner
        ArrayAdapter<CharSequence> monthAdapter =
                ArrayAdapter.createFromResource(
                        this,
                        R.array.months,
                        R.layout.item_month_selected
                );

        monthAdapter.setDropDownViewResource(
                R.layout.item_month_dropdown
        );

        spinnerMonth.setAdapter(monthAdapter);

    }


    private void setupRebateSlider() {

        seekBarRebate.setMax(5);
        seekBarRebate.setProgress(0);

        tvRebateValue.setText("0%");

        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        rebatePercentage = progress;

                        tvRebateValue.setText(
                                progress + "%"
                        );

                        if (fromUser) {
                            resultCard.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }

                });

    }

    private void setupCalculateButton() {

        btnCalculate.setOnClickListener(v -> {

            calculateElectricityBill();

        });

    }

    private void calculateElectricityBill() {

        String selectedMonth = spinnerMonth.getSelectedItem().toString();

        String unitsInput = etUnits.getText().toString().trim();

        if (unitsInput.isEmpty()) {

            etUnits.setError("Please enter electricity usage");

            etUnits.requestFocus();

            Toast.makeText(
                    this,
                    "Electricity usage is required.",
                    Toast.LENGTH_SHORT
            ).show();

            resultCard.setVisibility(View.GONE);

            return;
        }

        int units;

        try {

            units = Integer.parseInt(unitsInput);

        } catch (NumberFormatException e) {

            etUnits.setError("Please enter a valid number");

            return;
        }

        if (units < 1 || units > 1000) {

            etUnits.setError("Usage must be between 1 and 1000 kWh");

            Toast.makeText(
                    this,
                    "Please enter between 1 and 1000 kWh.",
                    Toast.LENGTH_LONG
            ).show();

            resultCard.setVisibility(View.GONE);

            return;
        }

        double totalCharges = calculateTotalCharges(units);

        double rebateAmount =
                totalCharges * rebatePercentage / 100.0;

        double finalCost = totalCharges - rebateAmount;

        boolean isSaved = databaseHelper.insertBill(
                selectedMonth,
                units,
                rebatePercentage,
                totalCharges,
                finalCost
        );

        if (isSaved) {
            Toast.makeText(this, "Bill saved successfully!",
                    Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to save bill!",
                    Toast.LENGTH_SHORT).show();
        }

        displayResults(
                selectedMonth,
                units,
                totalCharges,
                rebateAmount,
                finalCost
        );

    }

    private double calculateTotalCharges(int units) {

        double total = 0.0;

        if (units > 0) {

            int block1 = Math.min(units, 200);

            total += block1 * 0.218;

        }

        if (units > 200) {

            int block2 = Math.min(units - 200, 100);

            total += block2 * 0.334;

        }

        if (units > 300) {

            int block3 = Math.min(units - 300, 300);

            total += block3 * 0.516;

        }

        if (units > 600) {

            int block4 = Math.min(units - 600, 400);

            total += block4 * 0.546;

        }

        return total;

    }

    private void displayResults(
            String month,
            int units,
            double totalCharges,
            double rebateAmount,
            double finalCost) {

        String formattedTotal = String.format(
                Locale.US,
                "RM %.2f",
                totalCharges
        );

        String formattedFinal = String.format(
                Locale.US,
                "RM %.2f",
                finalCost
        );

        String formattedRebate = String.format(
                Locale.US,
                "RM %.2f",
                rebateAmount
        );

        tvTotalCharges.setText(
                "Total Charges: " + formattedTotal
        );

        tvFinalCost.setText(
                "Final Cost: " + formattedFinal
        );

        resultCard.setVisibility(View.VISIBLE);

        Toast.makeText(
                this,
                "Bill calculated successfully for " + month + "!",
                Toast.LENGTH_SHORT
        ).show();

    }

}
