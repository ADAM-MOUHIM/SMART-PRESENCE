package com.example.emsismartpresence;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;

public class Home extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.menu);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.home), (v, insets) -> insets);

        TextView adminName = findViewById(R.id.dashboard_adminName);
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser != null) {
            String email = currentUser.getEmail();

            FirebaseFirestore.getInstance()
                    .collection("utilisateurs")
                    .document(email)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String name = documentSnapshot.getString("prenom");
                            if (name != null && !name.isEmpty()) {
                                adminName.setText("Mr/Mme " + name);
                            } else {
                                adminName.setText("Utilisateur");
                            }
                        } else {
                            adminName.setText("Utilisateur");
                        }
                    })
                    .addOnFailureListener(e -> adminName.setText("Utilisateur"));
        } else {
            adminName.setText("Utilisateur");
        }


        // Navigation
        findViewById(R.id.card2).setOnClickListener(v ->
                startActivity(new Intent(Home.this, AbsenceActivity.class)));

        findViewById(R.id.history).setOnClickListener(v ->
                startActivity(new Intent(Home.this, HistoryActivity.class)));

        findViewById(R.id.card4).setOnClickListener(v ->
                startActivity(new Intent(Home.this, assistant_virtuel.class)));

        findViewById(R.id.card5).setOnClickListener(v ->
                startActivity(new Intent(Home.this, Maps.class)));

        findViewById(R.id.card6).setOnClickListener(v ->
                startActivity(new Intent(Home.this, PlanningActivity.class)));

        findViewById(R.id.card7).setOnClickListener(v ->
                startActivity(new Intent(Home.this, DocumentActivity.class)));
        findViewById(R.id.card8).setOnClickListener(v ->
                startActivity(new Intent(Home.this, RattrapageActivity.class)));

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.item_settings) {
            startActivity(new Intent(this, ParametresActivity.class));
            return true;
        } else if (id == R.id.item_help) {
            startActivity(new Intent(this, AideActivity.class));
            return true;
        } else if (id == R.id.item_about) {
            startActivity(new Intent(this, AProposActivity.class));
            return true;
        } else if (id == R.id.item_logout) {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, Signin.class));
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
