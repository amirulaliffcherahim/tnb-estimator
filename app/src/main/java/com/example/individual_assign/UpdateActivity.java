package com.example.individual_assign;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class UpdateActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText editTextUnit;
    SeekBar seekBarRebate;
    TextView textViewRebate;
    Button buttonUpdate, buttonBack;
    DataHelper dbHelper;
    String[] months;
    String billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update);
        getSupportActionBar().setTitle(R.string.title_update);

        dbHelper = new DataHelper(this);
        months = getResources().getStringArray(R.array.months);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, months);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        editTextUnit = findViewById(R.id.editTextUnit);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textViewRebate = findViewById(R.id.textViewRebate);
        buttonUpdate = findViewById(R.id.buttonUpdate);
        buttonBack = findViewById(R.id.buttonBack);

        billId = getIntent().getStringExtra("id");
        if (billId == null) {
            finish();
            return;
        }

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textViewRebate.setText(getString(R.string.label_rebate) + " " + progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        loadBill();

        buttonUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateBill();
            }
        });

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void loadBill() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT month, unit, rebate FROM bill WHERE id = " + billId, null);
        if (cursor.moveToFirst()) {
            String month = cursor.getString(0);
            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(month)) {
                    spinnerMonth.setSelection(i);
                    break;
                }
            }
            editTextUnit.setText(String.valueOf(cursor.getInt(1)));
            seekBarRebate.setProgress(cursor.getInt(2));
            textViewRebate.setText(getString(R.string.label_rebate) + " " + cursor.getInt(2) + "%");
        } else {
            Toast.makeText(this, R.string.message_missing, Toast.LENGTH_SHORT).show();
            finish();
        }
        cursor.close();
    }

    private void updateBill() {
        editTextUnit.setError(null);
        String unitText = editTextUnit.getText().toString().trim();
        if (unitText.isEmpty()) {
            editTextUnit.setError(getString(R.string.error_unit_empty));
            editTextUnit.requestFocus();
            Toast.makeText(this, R.string.error_unit_empty, Toast.LENGTH_SHORT).show();
            return;
        }
        int unit;
        try {
            unit = Integer.parseInt(unitText);
        } catch (NumberFormatException e) {
            editTextUnit.setError(getString(R.string.error_unit_invalid));
            editTextUnit.requestFocus();
            Toast.makeText(this, R.string.error_unit_invalid, Toast.LENGTH_SHORT).show();
            return;
        }
        if (unit < 1 || unit > 1000) {
            editTextUnit.setError(getString(R.string.error_unit_range));
            editTextUnit.requestFocus();
            Toast.makeText(this, R.string.error_unit_range, Toast.LENGTH_SHORT).show();
            return;
        }

        int rebatePercent = seekBarRebate.getProgress();
        double totalCharges = calculateTotalCharges(unit);
        double finalCost = totalCharges - (totalCharges * rebatePercent / 100.0);

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("UPDATE bill SET month='" + spinnerMonth.getSelectedItem().toString() + "', unit=" + unit + ", total=" + totalCharges + ", rebate=" + rebatePercent + ", final_cost=" + finalCost + " WHERE id = " + billId);
        Toast.makeText(this, R.string.message_updated, Toast.LENGTH_SHORT).show();
        finish();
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
}
