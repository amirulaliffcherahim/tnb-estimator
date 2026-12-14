package com.example.individual_assign;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    TextView textViewMonth, textViewUnit, textViewTotal, textViewRebate, textViewFinal;
    Button buttonEdit, buttonDelete, buttonBack;
    DataHelper dbHelper;
    String billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        getSupportActionBar().setTitle(R.string.title_detail);

        dbHelper = new DataHelper(this);
        textViewMonth = findViewById(R.id.textViewMonth);
        textViewUnit = findViewById(R.id.textViewUnit);
        textViewTotal = findViewById(R.id.textViewTotal);
        textViewRebate = findViewById(R.id.textViewRebate);
        textViewFinal = findViewById(R.id.textViewFinal);
        buttonEdit = findViewById(R.id.buttonEdit);
        buttonDelete = findViewById(R.id.buttonDelete);
        buttonBack = findViewById(R.id.buttonBack);

        billId = getIntent().getStringExtra("id");
        if (billId == null) {
            finish();
            return;
        }

        buttonEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DetailActivity.this, UpdateActivity.class);
                intent.putExtra("id", billId);
                startActivity(intent);
            }
        });

        buttonDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(DetailActivity.this);
                builder.setTitle(R.string.dialog_delete_title);
                builder.setMessage(R.string.dialog_delete_message);
                builder.setPositiveButton(R.string.action_delete, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        db.execSQL("DELETE FROM bill WHERE id = " + billId);
                        Toast.makeText(DetailActivity.this, R.string.message_deleted, Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
                builder.setNegativeButton(R.string.action_cancel, null);
                builder.create().show();
            }
        });

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBill();
    }

    private void loadBill() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT month, unit, total, rebate, final_cost FROM bill WHERE id = " + billId, null);
        if (cursor.moveToFirst()) {
            textViewMonth.setText(cursor.getString(0));
            textViewUnit.setText(cursor.getInt(1) + " kWh");
            textViewTotal.setText(String.format(Locale.US, "RM %.2f", cursor.getDouble(2)));
            textViewRebate.setText(cursor.getInt(3) + "%");
            textViewFinal.setText(String.format(Locale.US, "RM %.2f", cursor.getDouble(4)));
            cursor.close();
        } else {
            cursor.close();
            Toast.makeText(this, R.string.message_missing, Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
