package com.example.myapplication;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.HashMap;
import java.util.List;

public class AttendanceSheetActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_sheet);

        TableLayout tableLayout = findViewById(R.id.tableLayout);
        AttendanceStorage storage = new AttendanceStorage(this);
        List<HashMap<String, String>> logs = storage.getLogs();

        int index = 0;

        for (HashMap<String, String> log : logs) {
            TableRow row = new TableRow(this);
            // Padding for the whole row
            row.setPadding(20, 30, 20, 30);

            // Zebra Striping: Alternate background color for readability
            if (index % 2 == 0) {
                row.setBackgroundColor(Color.parseColor("#10000000")); // Very light gray
            } else {
                row.setBackgroundColor(Color.TRANSPARENT);
            }

            // 1. Name Column (Weight = 2)
            TextView nameText = new TextView(this);
            nameText.setText(log.get("name"));
            nameText.setTextColor(Color.BLACK);
            nameText.setTextSize(16f);
            nameText.setTypeface(null, android.graphics.Typeface.BOLD);
            TableRow.LayoutParams paramsName = new TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 2f);
            nameText.setLayoutParams(paramsName);

            // 2. Date Column (Weight = 1.2)
            TextView dateText = new TextView(this);
            dateText.setText(log.get("date"));
            dateText.setTextColor(Color.DKGRAY);
            dateText.setTextSize(14f);
            dateText.setGravity(Gravity.CENTER);
            TableRow.LayoutParams paramsDate = new TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1.2f);
            dateText.setLayoutParams(paramsDate);

            // 3. Time Column (Weight = 1)
            TextView timeText = new TextView(this);
            timeText.setText(log.get("time"));
            timeText.setTextColor(Color.parseColor("#4CAF50")); // Green text for time
            timeText.setTextSize(14f);
            timeText.setGravity(Gravity.END);
            TableRow.LayoutParams paramsTime = new TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f);
            timeText.setLayoutParams(paramsTime);

            // Add Views to Row
            row.addView(nameText);
            row.addView(dateText);
            row.addView(timeText);

            // Add Row to Table
            tableLayout.addView(row);

            index++;
        }
    }
}