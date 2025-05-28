package com.example.emsismartpresence;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class HistoryActivity extends AppCompatActivity {
    private ListView historyList;
    private ArrayList<String> historyItems = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;
    private List<Map<String, Object>> historyRawData = new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);


        historyList = findViewById(R.id.historyListView);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, historyItems);
        historyList.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser != null) {
            fetchHistory(currentUser.getUid());
        }
        historyList.setOnItemClickListener((parent, view, position, id) -> {
            Map<String, Object> selected = historyRawData.get(position);

            Intent intent = new Intent(HistoryActivity.this, PresenceDetailActivity.class);
            intent.putExtra("groupe", selected.get("groupe").toString());
            intent.putExtra("site", selected.get("site").toString());
            intent.putExtra("date", selected.get("date").toString());
            startActivity(intent);
        });
    }

    private void fetchHistory(String profId) {
        db.collection("history")
                .whereEqualTo("profId", profId)
                .get()
                .addOnSuccessListener(query -> {
                    historyItems.clear();
                    historyRawData.clear();

                    for (QueryDocumentSnapshot doc : query) {
                        String groupe = doc.getString("groupe");
                        String site = doc.getString("site");
                        String date = doc.getString("date");
                        Long count = doc.getLong("nbPresents");

                        String entry = "Présence le " + date + " - " + groupe + " - " + site + " (" + count + " présents)";
                        historyItems.add(entry);
                        historyRawData.add(doc.getData()); // pour récupérer les champs plus tard
                    }

                    adapter.notifyDataSetChanged();
                });

    }
}