package com.example.emsismartpresence;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class RattrapageActivity extends AppCompatActivity {

    private ListView rattrapageListView;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> rattrapageList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rattrapage);

        rattrapageListView = findViewById(R.id.rattrapageListView);
        rattrapageList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rattrapageList);
        rattrapageListView.setAdapter(adapter);

        fetchRattrapages();
    }

    private void fetchRattrapages() {
        FirebaseFirestore.getInstance().collection("rattrapages")
                .get()
                .addOnSuccessListener(query -> {
                    for (QueryDocumentSnapshot doc : query) {
                        String date = doc.getString("date");
                        String groupe = doc.getString("groupe");
                        String module = doc.getString("module");
                        String site = doc.getString("site");

                        if (date != null && groupe != null && module != null && site != null) {
                            String item = "📅 " + date +
                                    "\nGroupe : " + groupe +
                                    "\nModule : " + module +
                                    "\nSite : " + site;
                            rattrapageList.add(item);
                        }
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
