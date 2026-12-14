package com.example.individual_assign;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    TextView textViewEmpty;
    Button buttonBack;
    DataHelper dbHelper;
    ArrayList<String> rows = new ArrayList<>();
    ArrayList<String> rowIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        getSupportActionBar().setTitle(R.string.title_history);

        dbHelper = new DataHelper(this);
        listViewBills = findViewById(R.id.listViewBills);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        buttonBack = findViewById(R.id.buttonBack);

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        listViewBills.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
                intent.putExtra("id", rowIds.get(position));
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    private void refreshList() {
        rows.clear();
        rowIds.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, month, final_cost FROM bill ORDER BY id", null);
        while (cursor.moveToNext()) {
            rowIds.add(String.valueOf(cursor.getInt(0)));
            rows.add(cursor.getString(1) + "   " + String.format(Locale.US, "RM %.2f", cursor.getDouble(2)));
        }
        cursor.close();

        if (rows.isEmpty()) {
            textViewEmpty.setVisibility(View.VISIBLE);
            listViewBills.setVisibility(View.GONE);
        } else {
            textViewEmpty.setVisibility(View.GONE);
            listViewBills.setVisibility(View.VISIBLE);
        }

        listViewBills.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows));
    }
}
