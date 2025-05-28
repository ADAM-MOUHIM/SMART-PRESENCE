package com.example.emsismartpresence;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.google.firebase.firestore.SetOptions;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    private EditText editNom, editPrenom, editTelephone, editEmail;
    private Button btnSave;

    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);  // your layout file

        editNom = findViewById(R.id.editNom);
        editPrenom = findViewById(R.id.editPrenom);
        editTelephone = findViewById(R.id.editTelephone);
        editEmail = findViewById(R.id.editEmail);
        btnSave = findViewById(R.id.btnSave);

        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser != null) {
            String email = currentUser.getEmail();
            editEmail.setText(email);
            editEmail.setEnabled(false); // Don't allow changing email

            loadUserData(email);

            btnSave.setOnClickListener(v -> updateUserData(email));
        } else {
            Toast.makeText(this, "Utilisateur non connecté", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void loadUserData(String email) {
        db.collection("utilisateurs").document(email)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        editNom.setText(documentSnapshot.getString("nom"));
                        editPrenom.setText(documentSnapshot.getString("prenom"));
                        editTelephone.setText(documentSnapshot.getString("telephone"));
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Erreur chargement : " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void updateUserData(String email) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("nom", editNom.getText().toString());
        updates.put("prenom", editPrenom.getText().toString());
        updates.put("telephone", editTelephone.getText().toString());

        db.collection("utilisateurs").document(email)
                .set(updates, SetOptions.merge())  // ✅ will create or update
                .addOnSuccessListener(aVoid ->
                        Toast.makeText(this, "Modifications enregistrées ✅", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Erreur Firestore : " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
    }

