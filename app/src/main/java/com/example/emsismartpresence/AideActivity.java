package com.example.emsismartpresence;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class AideActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aide);

        Button btnSupport = findViewById(R.id.btnSupport);
        btnSupport.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:support@emsismartpresence.com")); // Replace with your email
            intent.putExtra(Intent.EXTRA_SUBJECT, "Besoin d'aide - EMSI SmartPresence");
            startActivity(Intent.createChooser(intent, "Envoyer un email..."));
        });
    }
}
