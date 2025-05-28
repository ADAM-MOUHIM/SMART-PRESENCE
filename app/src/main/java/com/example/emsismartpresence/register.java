package com.example.emsismartpresence;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class register extends AppCompatActivity {

    private EditText etEmail, etPassword, confpassword, reg_name;
    private Button btnRegister;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        confpassword = findViewById(R.id.conf_password);
        reg_name = findViewById(R.id.et_name);
        btnRegister = findViewById(R.id.btn_register);
        TextView tvLogin = findViewById(R.id.tvLoginClickable);



        btnRegister.setOnClickListener(v -> registerUser());
        tvLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(register.this, Signin.class); // Adjust if your login class has a different name
                startActivity(intent);
                finish();
            }
        });
    }

    private void storeUserInFirestore(String email, String name) {
        Map<String, Object> user = new HashMap<>();
        user.put("email", email);
        user.put("nom", name);
        user.put("prenom", ""); // you can add an EditText later
        user.put("telephone", "");
        user.put("date_inscription", new Timestamp(new Date()));

        db.collection("utilisateurs").document(email) // 📌 using email as doc ID
                .set(user)
                .addOnSuccessListener(unused ->
                        Toast.makeText(register.this, "Profil utilisateur créé ✅", Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(register.this, "Erreur Firestore : " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private void registerUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = confpassword.getText().toString().trim();
        String name = reg_name.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty() || name.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!confirmPassword.equals(password)) {
            Toast.makeText(this, "Les mots de passe ne correspondent pas", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        Toast.makeText(this, "Inscription réussie", Toast.LENGTH_SHORT).show();

                        if (user != null) {
                            storeUserInFirestore(email, name);
                        }

                        Intent i = new Intent(register.this, Signin.class);
                        i.putExtra("name", name);
                        startActivity(i);
                        finish();

                    } else {
                        Toast.makeText(this, "Erreur d'inscription : " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
