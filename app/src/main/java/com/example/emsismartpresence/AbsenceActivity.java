package com.example.emsismartpresence;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class AbsenceActivity extends AppCompatActivity {

    private Spinner spinnerGroupes, spinnerSites;
    private ListView listeEtudiants;
    private EditText etRemarque;
    private Button btnValider, btnRetour;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;
    private ArrayAdapter<String> etudiantsAdapter;
    private ArrayList<String> etudiantsList = new ArrayList<>();
    private Map<String, String> etudiantIdMap = new HashMap<>(); // nom => ID

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_absence);

        // 🔐 Auth check
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, Signin.class));
            finish();
            return;
        }

        // 🔗 Init UI
        spinnerGroupes = findViewById(R.id.spinnerGroupes);
        spinnerSites = findViewById(R.id.spinnerSites);
        listeEtudiants = findViewById(R.id.listeEtudiants);
        etRemarque = findViewById(R.id.etRemarque);
        btnValider = findViewById(R.id.btnValider);
        btnRetour = findViewById(R.id.btn_back_home); // Si tu as un bouton retour

        // 🔧 Adapter
        etudiantsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, etudiantsList);
        listeEtudiants.setAdapter(etudiantsAdapter);
        listeEtudiants.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);

        db = FirebaseFirestore.getInstance();

        chargerGroupes();
        chargerSites();

        spinnerGroupes.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                String selectedGroupe = spinnerGroupes.getSelectedItem().toString();
                chargerEtudiants(selectedGroupe);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnValider.setOnClickListener(v -> enregistrerPresence());

        if (btnRetour != null) {
            btnRetour.setOnClickListener(v -> {
                Intent intent = new Intent(AbsenceActivity.this, Home.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            });
        }
    }

    private void chargerGroupes() {
        db.collection("groupes").get()
                .addOnSuccessListener(query -> {
                    List<String> groupes = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : query) {
                        String nom = doc.getString("nom");
                        if (nom != null) groupes.add(nom);
                    }
                    spinnerGroupes.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, groupes));
                })
                .addOnFailureListener(e -> Log.e("DEBUG_ABS", "Erreur chargement groupes: " + e.getMessage()));
    }

    private void chargerSites() {
        List<String> sites = Arrays.asList("Site A", "Site B", "Site C");
        spinnerSites.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, sites));
    }

    private void chargerEtudiants(String groupeNom) {
        db.collection("etudiants")
                .whereEqualTo("groupeId", groupeNom)
                .get()
                .addOnSuccessListener(query -> {
                    etudiantsList.clear();
                    etudiantIdMap.clear();
                    for (QueryDocumentSnapshot doc : query) {
                        String nom = doc.getString("nom");
                        if (nom != null) {
                            etudiantsList.add(nom);
                            etudiantIdMap.put(nom, doc.getId());
                        }
                    }
                    etudiantsAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Log.e("DEBUG_ABS", "Erreur chargement étudiants: " + e.getMessage()));
    }

    private void enregistrerPresence() {
        ArrayList<String> presents = new ArrayList<>();
        for (int i = 0; i < listeEtudiants.getCount(); i++) {
            if (listeEtudiants.isItemChecked(i)) {
                String nom = etudiantsAdapter.getItem(i);
                presents.add(etudiantIdMap.get(nom));
            }
        }

        String groupe = spinnerGroupes.getSelectedItem().toString();
        String site = spinnerSites.getSelectedItem().toString();
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String remarque = etRemarque.getText().toString();
        String profId = currentUser.getUid();

        Map<String, Object> data = new HashMap<>();
        data.put("groupeId", groupe);
        data.put("site", site);
        data.put("date", date);
        data.put("presents", presents);
        data.put("remarque", remarque);
        data.put("profId", profId);

        db.collection("absences").add(data)
                .addOnSuccessListener(doc -> {
                    Toast.makeText(this, "Présence enregistrée !", Toast.LENGTH_SHORT).show();

                    // ✅ Ajout dans "history"
                    Map<String, Object> historyEntry = new HashMap<>();
                    historyEntry.put("groupe", groupe);
                    historyEntry.put("site", site);
                    historyEntry.put("date", date);
                    historyEntry.put("profId", profId);
                    historyEntry.put("nbPresents", presents.size());

                    db.collection("history").add(historyEntry);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}
