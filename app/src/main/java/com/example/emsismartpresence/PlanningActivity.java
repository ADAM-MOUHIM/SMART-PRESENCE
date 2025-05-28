package com.example.emsismartpresence;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ExpandableListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.*;

import java.util.*;

public class PlanningActivity extends AppCompatActivity {

    private ExpandableListView emploiListView;
    private Map<String, List<String>> emploiMap = new LinkedHashMap<>();
    private List<String> jours = Arrays.asList("Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi");
    private PlanningExpandableAdapter adapter;

    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_planning);

        emploiListView = findViewById(R.id.emploiListView);

        adapter = new PlanningExpandableAdapter(this, jours, emploiMap);
        emploiListView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser != null) {
            fetchPlanning(currentUser.getUid());
        }
    }

    private void fetchPlanning(String profId) {
        db.collection("emplois")
                .whereEqualTo("profId", profId)
                .get()
                .addOnSuccessListener(query -> {
                    for (String jour : jours) {
                        emploiMap.put(jour, new ArrayList<>());
                    }

                    for (QueryDocumentSnapshot doc : query) {
                        String jour = doc.getString("jour");
                        String horaire = doc.getString("horaire");
                        String module = doc.getString("module");
                        String salle = doc.getString("salle");

                        if (jour != null && horaire != null && module != null && salle != null) {
                            String line = horaire + " : " + module + " (Salle " + salle + ")";
                            if (emploiMap.containsKey(jour)) {
                                emploiMap.get(jour).add(line);
                            }
                        }
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
