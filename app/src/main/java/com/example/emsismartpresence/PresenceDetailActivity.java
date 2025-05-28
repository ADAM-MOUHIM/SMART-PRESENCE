package com.example.emsismartpresence;

import static android.content.Intent.getIntent;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class PresenceDetailActivity extends AppCompatActivity {

    private ListView listView;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> presentStudents = new ArrayList<>();
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_presence_detail);

        listView = findViewById(R.id.presentListView);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, presentStudents);
        listView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        String groupe = getIntent().getStringExtra("groupe");
        String site = getIntent().getStringExtra("site");
        String date = getIntent().getStringExtra("date");

        fetchPresentEtudiants(groupe, site, date);
    }

    private void fetchPresentEtudiants(String groupe, String site, String date) {
        db.collection("absences")
                .whereEqualTo("groupeId", groupe)
                .whereEqualTo("site", site)
                .whereEqualTo("date", date)
                .get()
                .addOnSuccessListener(query -> {
                    if (!query.isEmpty()) {
                        List<String> presentIds = (List<String>) query.getDocuments().get(0).get("presents");
                        if (presentIds == null) return;

                        for (String id : presentIds) {
                            db.collection("etudiants").document(id).get()
                                    .addOnSuccessListener(studentDoc -> {
                                        String nom = studentDoc.getString("nom");
                                        if (nom != null) {
                                            presentStudents.add(nom);
                                            adapter.notifyDataSetChanged();
                                        }
                                    });
                        }
                    }
                });
    }
}