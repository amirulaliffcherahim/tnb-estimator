package com.example.individual_assign;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText editTextUnit;
    SeekBar seekBarRebate;
    TextView textViewRebate, textViewTotal, textViewFinal;
    Button buttonCalculate, buttonSave, buttonHistory;
    DataHelper dbHelper;
    String[] months;
    int unitUsed, rebatePercent;
    double totalCharges, finalCost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        getSupportActionBar().setTitle(R.string.app_name);

        dbHelper = new DataHelper(this);
        months = getResources().getStringArray(R.array.months);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, months);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        editTextUnit = findViewById(R.id.editTextUnit);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textViewRebate = findViewById(R.id.textViewRebate);
        textViewTotal = findViewById(R.id.textViewTotal);
        textViewFinal = findViewById(R.id.textViewFinal);
        buttonCalculate = findViewById(R.id.buttonCalculate);
        buttonSave = findViewById(R.id.buttonSave);
        buttonHistory = findViewById(R.id.buttonHistory);

        textViewRebate.setText(getString(R.string.label_rebate) + " 0%");
        textViewTotal.setText(getString(R.string.label_total) + " " + String.format(Locale.US, "RM %.2f", 0.0));
        textViewFinal.setText(getString(R.string.label_final) + " " + String.format(Locale.US, "RM %.2f", 0.0));

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebatePercent = progress;
                textViewRebate.setText(getString(R.string.label_rebate) + " " + progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        buttonCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateAndCalculate()) {
                    showResult();
                }
            }
        });

        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateAndCalculate()) {
                    saveBill();
                    showResult();
                }
            }
        });

        buttonHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, HistoryActivity.class));
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_about) {
            startActivity(new Intent(MainActivity.this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private boolean validateAndCalculate() {
        editTextUnit.setError(null);
        String unitText = editTextUnit.getText().toString().trim();
        if (unitText.isEmpty()) {
            editTextUnit.setError(getString(R.string.error_unit_empty));
            editTextUnit.requestFocus();
            Toast.makeText(this, R.string.error_unit_empty, Toast.LENGTH_SHORT).show();
            return false;
        }
        int unit;
        try {
            unit = Integer.parseInt(unitText);
        } catch (NumberFormatException e) {
            editTextUnit.setError(getString(R.string.error_unit_invalid));
            editTextUnit.requestFocus();
            Toast.makeText(this, R.string.error_unit_invalid, Toast.LENGTH_SHORT).show();
            return false;
        }
        if (unit < 1 || unit > 1000) {
            editTextUnit.setError(getString(R.string.error_unit_range));
            editTextUnit.requestFocus();
            Toast.makeText(this, R.string.error_unit_range, Toast.LENGTH_SHORT).show();
            return false;
        }
        unitUsed = unit;
        rebatePercent = seekBarRebate.getProgress();
        totalCharges = calculateTotalCharges(unit);
        finalCost = totalCharges - (totalCharges * rebatePercent / 100.0);
        return true;
    }

    private double calculateTotalCharges(int unit) {
        double total = 0;
        int remaining = unit;
        int block = Math.min(remaining, 200);
        total = total + block * 0.218;
        remaining = remaining - block;
        block = Math.min(remaining, 100);
        total = total + block * 0.334;
        remaining = remaining - block;
        block = Math.min(remaining, 300);
        total = total + block * 0.516;
        remaining = remaining - block;
        if (remaining > 0) {
            total = total + remaining * 0.546;
        }
        return total;
    }

    private void showResult() {
        textViewTotal.setText(getString(R.string.label_total) + " " + String.format(Locale.US, "RM %.2f", totalCharges));
        textViewFinal.setText(getString(R.string.label_final) + " " + String.format(Locale.US, "RM %.2f", finalCost));
    }

    private void saveBill() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("INSERT INTO bill(month, unit, total, rebate, final_cost) VALUES('" + spinnerMonth.getSelectedItem().toString() + "', " + unitUsed + ", " + totalCharges + ", " + rebatePercent + ", " + finalCost + ")");
        Toast.makeText(this, R.string.message_saved, Toast.LENGTH_SHORT).show();
    }
}
