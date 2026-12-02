
package com.example.wattwise;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.LinearLayout;
import android.text.InputType;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private ListView listViewHistory;
    private TextView tvEmptyHistory;

    private Spinner spinnerMonthFilter;

    private ArrayList<String> billList;
    private ArrayList<Integer> billIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        databaseHelper = new DatabaseHelper(this);

        listViewHistory = findViewById(R.id.listViewHistory);
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory);
        spinnerMonthFilter = findViewById(R.id.spinnerMonthFilter);

        billList = new ArrayList<>();
        billIds = new ArrayList<>();

// Month filter options
        ArrayList<String> monthOptions = new ArrayList<>();

        monthOptions.add("All Months");
        monthOptions.add("January");
        monthOptions.add("February");
        monthOptions.add("March");
        monthOptions.add("April");
        monthOptions.add("May");
        monthOptions.add("June");
        monthOptions.add("July");
        monthOptions.add("August");
        monthOptions.add("September");
        monthOptions.add("October");
        monthOptions.add("November");
        monthOptions.add("December");

        ArrayAdapter<String> monthFilterAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                monthOptions
        );

        monthFilterAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonthFilter.setAdapter(monthFilterAdapter);

// Reload history when a month is selected
        spinnerMonthFilter.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        loadHistory();
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                }
        );

        loadHistory();

        // Home navigation
        TextView navHome = findViewById(R.id.navHome);

        navHome.setOnClickListener(v -> {
            finish();
        });

        // About navigation
        TextView navAbout = findViewById(R.id.navAbout);

        navAbout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    HistoryActivity.this,
                    AboutActivity.class
            );
            startActivity(intent);
        });
    }

    private void loadHistory() {

        billList.clear();
        billIds.clear();

        Cursor cursor = databaseHelper.getAllBills();

        if (cursor != null) {

            if (cursor.moveToFirst()) {

                do {
                    int id = cursor.getInt(
                            cursor.getColumnIndexOrThrow("id"));

                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow("month"));

                    // Check selected month
                    String selectedMonth = spinnerMonthFilter.getSelectedItem().toString();

                    if (!selectedMonth.equals("All Months")
                            && !selectedMonth.equals(month)) {
                        continue;
                    }

                    int units = cursor.getInt(
                            cursor.getColumnIndexOrThrow("units"));

                    int rebate = cursor.getInt(
                            cursor.getColumnIndexOrThrow("rebate"));

                    double total = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("total_charges"));

                    double finalCost = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("final_cost"));

                    String record = month +
                            "\nUsage: " + units + " kWh" +
                            "\nRebate: " + rebate + "%" +
                            "\nTotal Charges: RM " +
                            String.format(Locale.US, "%.2f", total) +
                            "\nFinal Cost: RM " +
                            String.format(Locale.US, "%.2f", finalCost);

                    billList.add(record);
                    billIds.add(id);

                } while (cursor.moveToNext());
            }

            cursor.close();
        }

        if (billList.isEmpty()) {

            tvEmptyHistory.setVisibility(View.VISIBLE);
            listViewHistory.setVisibility(View.GONE);

            if (spinnerMonthFilter.getSelectedItemPosition() == 0) {
                tvEmptyHistory.setText(
                        "No bill records yet. Calculate your first bill to see it here."
                );
            } else {
                tvEmptyHistory.setText(
                        "No bill records found for "
                                + spinnerMonthFilter.getSelectedItem().toString()
                                + "."
                );
            }

        } else {
            tvEmptyHistory.setVisibility(View.GONE);
            listViewHistory.setVisibility(View.VISIBLE);
        }

        // Display records using custom card layout
        HistoryAdapter adapter = new HistoryAdapter();
        listViewHistory.setAdapter(adapter);

        // Open Bill Details Page when a record is selected
        listViewHistory.setOnItemClickListener((parent, view, position, id) -> {

            int selectedId = billIds.get(position);

            Intent intent = new Intent(
                    HistoryActivity.this,
                    BillDetailsActivity.class
            );

            intent.putExtra("BILL_ID", selectedId);

            startActivity(intent);
        });
    }

    // Edit selected bill record
    private void showEditDialog(int position) {

        int selectedId = billIds.get(position);

        Cursor cursor = databaseHelper.getAllBills();

        String currentMonth = "";
        int currentUnits = 0;
        int currentRebate = 0;

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    if (cursor.getInt(cursor.getColumnIndexOrThrow("id")) == selectedId) {
                        currentMonth = cursor.getString(cursor.getColumnIndexOrThrow("month"));
                        currentUnits = cursor.getInt(cursor.getColumnIndexOrThrow("units"));
                        currentRebate = cursor.getInt(cursor.getColumnIndexOrThrow("rebate"));
                        break;
                    }
                } while (cursor.moveToNext());
            }
            cursor.close();
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 10);

        Spinner spinnerMonth = new Spinner(this);

        ArrayAdapter<CharSequence> monthAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.months,
                android.R.layout.simple_spinner_item
        );

        monthAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(monthAdapter);

        int monthPosition = monthAdapter.getPosition(currentMonth);
        if (monthPosition >= 0) {
            spinnerMonth.setSelection(monthPosition);
        }

        EditText etUnits = new EditText(this);
        etUnits.setHint("Electricity Usage (kWh)");
        etUnits.setInputType(InputType.TYPE_CLASS_NUMBER);
        etUnits.setText(String.valueOf(currentUnits));

        EditText etRebate = new EditText(this);
        etRebate.setHint("Rebate (0-5%)");
        etRebate.setInputType(InputType.TYPE_CLASS_NUMBER);
        etRebate.setText(String.valueOf(currentRebate));

        layout.addView(spinnerMonth);
        layout.addView(etUnits);
        layout.addView(etRebate);

        new AlertDialog.Builder(this)
                .setTitle("Edit Bill Record")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {

                    String month = spinnerMonth.getSelectedItem().toString();
                    String unitsText = etUnits.getText().toString().trim();
                    String rebateText = etRebate.getText().toString().trim();

                    if (unitsText.isEmpty() || rebateText.isEmpty()) {
                        Toast.makeText(this, "Please fill in all fields!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int units = Integer.parseInt(unitsText);
                    int rebate = Integer.parseInt(rebateText);

                    if (units < 1 || units > 1000 || rebate < 0 || rebate > 5) {
                        Toast.makeText(this, "Usage must be 1-1000 kWh and rebate must be 0-5%!", Toast.LENGTH_LONG).show();
                        return;
                    }

                    double total = calculateTotalCharges(units);
                    double finalCost = total - (total * rebate / 100.0);

                    boolean updated = databaseHelper.updateBill(
                            selectedId,
                            month,
                            units,
                            rebate,
                            total,
                            finalCost
                    );

                    if (updated) {
                        Toast.makeText(this, "Bill record updated successfully!", Toast.LENGTH_SHORT).show();
                        loadHistory();
                    } else {
                        Toast.makeText(this, "Failed to update bill record!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Calculate electricity charges using progressive tariff
    private double calculateTotalCharges(int units) {

        double total = 0;

        if (units > 0) {
            total += Math.min(units, 200) * 0.218;
        }

        if (units > 200) {
            total += Math.min(units - 200, 100) * 0.334;
        }

        if (units > 300) {
            total += Math.min(units - 300, 300) * 0.516;
        }

        if (units > 600) {
            total += Math.min(units - 600, 400) * 0.546;
        }

        return total;
    }

    // Custom adapter for History cards
    private class HistoryAdapter extends ArrayAdapter<String> {

        public HistoryAdapter() {
            super(HistoryActivity.this, 0, billList);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {

            if (convertView == null) {
                convertView = LayoutInflater.from(HistoryActivity.this)
                        .inflate(R.layout.item_bill_history, parent, false);
            }

            String record = billList.get(position);
            String[] details = record.split("\n");

            TextView tvMonth = convertView.findViewById(R.id.tvBillMonth);
            TextView tvFinalCost = convertView.findViewById(R.id.tvBillFinalCost);
            TextView tvBillStatus = convertView.findViewById(R.id.tvBillStatus);

            tvMonth.setText(details[0]);

            tvFinalCost.setText(
                    details[4].replace("Final Cost: ", "")
            );

            // Identify the latest bill record
            if (position == 0) {
                tvBillStatus.setText("LATEST");
            } else {
                tvBillStatus.setText("PREVIOUS");
            }

            return convertView;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && listViewHistory != null) {
            loadHistory();
        }
    }
}
