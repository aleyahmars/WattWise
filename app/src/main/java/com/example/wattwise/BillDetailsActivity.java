package com.example.wattwise;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import android.app.AlertDialog;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

public class BillDetailsActivity extends AppCompatActivity {

    DatabaseHelper databaseHelper;

    TextView tvDetailMonth, tvDetailUsage, tvDetailTotal;
    TextView tvDetailRebate, tvDetailFinalCost;

    Button btnEditBill, btnDeleteBill;

    int billId;
    String currentMonth;
    int currentUnits;
    int currentRebate;
    double currentTotal;
    double currentFinalCost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_details);

        databaseHelper = new DatabaseHelper(this);

        tvDetailMonth = findViewById(R.id.tvDetailMonth);
        tvDetailUsage = findViewById(R.id.tvDetailUsage);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailFinalCost = findViewById(R.id.tvDetailFinalCost);

        btnEditBill = findViewById(R.id.btnEditBill);
        btnDeleteBill = findViewById(R.id.btnDeleteBill);

        billId = getIntent().getIntExtra("BILL_ID", -1);

        loadBillDetails();

        btnEditBill.setOnClickListener(v -> showEditDialog());

        btnDeleteBill.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void loadBillDetails() {

        Cursor cursor = databaseHelper.getAllBills();

        if (cursor != null) {

            boolean found = false;

            while (cursor.moveToNext()) {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                );

                if (id == billId) {

                    currentMonth = cursor.getString(
                            cursor.getColumnIndexOrThrow("month")
                    );

                    currentUnits = cursor.getInt(
                            cursor.getColumnIndexOrThrow("units")
                    );

                    currentRebate = cursor.getInt(
                            cursor.getColumnIndexOrThrow("rebate")
                    );

                    currentTotal = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("total_charges")
                    );

                    currentFinalCost = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("final_cost")
                    );

                    found = true;
                    break;
                }
            }

            cursor.close();

            if (found) {
                displayBillDetails();
            } else {
                Toast.makeText(this,
                        "Bill record not found",
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    private void displayBillDetails() {

        tvDetailMonth.setText(currentMonth);
        tvDetailUsage.setText(currentUnits + " kWh");
        tvDetailTotal.setText(String.format("RM %.2f", currentTotal));
        tvDetailRebate.setText(currentRebate + "%");
        tvDetailFinalCost.setText(
                String.format("RM %.2f", currentFinalCost)
        );
    }

    private void showEditDialog() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 10);

        Spinner spinnerMonth = new Spinner(this);

        ArrayAdapter<CharSequence> adapter =
                ArrayAdapter.createFromResource(
                        this,
                        R.array.months,
                        android.R.layout.simple_spinner_item
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        EditText etUnits = new EditText(this);
        etUnits.setHint("Enter usage (kWh)");
        etUnits.setInputType(2);
        etUnits.setText(String.valueOf(currentUnits));

        EditText etRebate = new EditText(this);
        etRebate.setHint("Enter rebate (0-5)");
        etRebate.setInputType(2);
        etRebate.setText(String.valueOf(currentRebate));

        layout.addView(spinnerMonth);
        layout.addView(etUnits);
        layout.addView(etRebate);

        int monthPosition = adapter.getPosition(currentMonth);

        if (monthPosition >= 0) {
            spinnerMonth.setSelection(monthPosition);
        }

        new AlertDialog.Builder(this)
                .setTitle("Edit Bill Details")
                .setView(layout)
                .setPositiveButton("Update", (dialog, which) -> {

                    String month = spinnerMonth.getSelectedItem().toString();

                    String unitsText = etUnits.getText().toString().trim();
                    String rebateText = etRebate.getText().toString().trim();

                    if (unitsText.isEmpty() || rebateText.isEmpty()) {
                        Toast.makeText(this,
                                "Please fill in all fields",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int units = Integer.parseInt(unitsText);
                    int rebate = Integer.parseInt(rebateText);

                    if (units < 1 || units > 1000) {
                        Toast.makeText(this,
                                "Usage must be between 1 and 1000 kWh",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (rebate < 0 || rebate > 5) {
                        Toast.makeText(this,
                                "Rebate must be between 0 and 5%",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double total = calculateTotalCharges(units);
                    double finalCost = total - (total * rebate / 100.0);

                    boolean updated = databaseHelper.updateBill(
                            billId,
                            month,
                            units,
                            rebate,
                            total,
                            finalCost
                    );

                    if (updated) {
                        Toast.makeText(this,
                                "Bill updated successfully",
                                Toast.LENGTH_SHORT).show();

                        loadBillDetails();
                    } else {
                        Toast.makeText(this,
                                "Unable to update bill",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private double calculateTotalCharges(int units) {

        double total = 0;

        if (units <= 200) {
            total = units * 0.218;
        } else if (units <= 300) {
            total = (200 * 0.218)
                    + ((units - 200) * 0.334);
        } else if (units <= 600) {
            total = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);
        } else if (units <= 1000) {
            total = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        return total;
    }

    private void showDeleteConfirmation() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this bill record?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted = databaseHelper.deleteBill(billId);

                    if (deleted) {
                        Toast.makeText(this,
                                "Bill deleted successfully",
                                Toast.LENGTH_SHORT).show();

                        finish();
                    } else {
                        Toast.makeText(this,
                                "Unable to delete bill",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
