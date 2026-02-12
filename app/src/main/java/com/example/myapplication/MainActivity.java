package com.example.myapplication;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Check Permissions
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.CAMERA}, 100);
        }

        // 1. Add New Face Button
        findViewById(R.id.btnAddFace).setOnClickListener(v ->
                startActivity(new Intent(this, AddFaceActivity.class)));

        // 2. Take Attendance Button
        findViewById(R.id.btnAttendance).setOnClickListener(v ->
                startActivity(new Intent(this, AttendanceActivity.class)));

        // 3. View Registered Faces Button (NEW)
        findViewById(R.id.btnViewFaces).setOnClickListener(v ->
                startActivity(new Intent(this, RegisteredFacesActivity.class)));

        // 4. View Attendance Sheet Button (NEW)
        findViewById(R.id.btnViewSheet).setOnClickListener(v ->
                startActivity(new Intent(this, AttendanceSheetActivity.class)));
    }
}