package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RegisteredFacesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_view); // Re-using a generic layout

        ListView listView = findViewById(R.id.listView);
        TextView title = findViewById(R.id.pageTitle);
        title.setText("Registered Employees");

        EmbeddingStore store = new EmbeddingStore(this);
        Map<String, float[]> allFaces = store.getAllEmbeddings();
        List<String> names = new ArrayList<>(allFaces.keySet());

        // Custom Adapter to use our Glass Row
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, R.layout.item_glass_row, R.id.textTitle, names) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView title = view.findViewById(R.id.textTitle);
                TextView subtitle = view.findViewById(R.id.textSubtitle);
                
                title.setText(getItem(position));
                subtitle.setText("Enrolled ID: " + (position + 1001)); // Fake ID for nice UI
                return view;
            }
        };

        listView.setAdapter(adapter);
    }
}