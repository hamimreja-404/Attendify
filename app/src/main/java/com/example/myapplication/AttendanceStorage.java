package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class AttendanceStorage {
    private static final String PREF_NAME = "AttendanceLog";
    private final SharedPreferences prefs;
    private final Gson gson;

    public AttendanceStorage(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public void logAttendance(String name) {
        List<HashMap<String, String>> logs = getLogs();

        String currentDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        String currentTime = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());

        boolean foundToday = false;

        // Check if this person already marked attendance TODAY
        for (HashMap<String, String> log : logs) {
            if (log.get("name").equals(name) && log.get("date").equals(currentDate)) {
                // UPDATE existing record (Overwrite time)
                log.put("time", currentTime);
                foundToday = true;
                break;
            }
        }

        // If not found for today, create NEW record
        if (!foundToday) {
            HashMap<String, String> newRecord = new HashMap<>();
            newRecord.put("name", name);
            newRecord.put("date", currentDate);
            newRecord.put("time", currentTime);
            logs.add(newRecord);
        }

        saveLogs(logs);
    }

    public List<HashMap<String, String>> getLogs() {
        String json = prefs.getString("logs", null);
        Type type = new TypeToken<ArrayList<HashMap<String, String>>>() {}.getType();
        return json == null ? new ArrayList<>() : gson.fromJson(json, type);
    }

    private void saveLogs(List<HashMap<String, String>> logs) {
        prefs.edit().putString("logs", gson.toJson(logs)).apply();
    }
}