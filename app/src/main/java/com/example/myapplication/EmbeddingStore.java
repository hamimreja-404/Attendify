package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class EmbeddingStore {
    private static final String PREF_NAME = "FaceDB";
    private final SharedPreferences prefs;
    private final Gson gson;
    private Map<String, float[]> dataMap;

    public EmbeddingStore(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
        loadMap();
    }

    private void loadMap() {
        String json = prefs.getString("embeddings", null);
        Type type = new TypeToken<HashMap<String, float[]>>() {}.getType();
        dataMap = json == null ? new HashMap<>() : gson.fromJson(json, type);
    }

    public void addFace(String name, float[] embedding) {
        dataMap.put(name, embedding);
        saveMap();
    }

    public Map<String, float[]> getAllEmbeddings() {
        return dataMap;
    }

    private void saveMap() {
        prefs.edit().putString("embeddings", gson.toJson(dataMap)).apply();
    }
}