package com.example.emsismartpresence;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Arrays;
import java.util.List;

public class DocumentActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_documents);

        RecyclerView recyclerView = findViewById(R.id.documentsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<DocumentModel> documents = Arrays.asList(
                new DocumentModel("Emploi du Temps", R.raw.c, "emploi.pdf")
        );

        DocumentAdapter adapter = new DocumentAdapter(this, documents);
        recyclerView.setAdapter(adapter);
    }
}
