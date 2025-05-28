package com.example.emsismartpresence;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AProposActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_apropos);

        TextView txtInfo = findViewById(R.id.txtAppInfo);
        txtInfo.setText("📱 EMSI SmartPresence\n\n" +
                "Version : 1.0.0\n" +
                "Développé par : Adam Mouhim\n" +
                "Oussama Mouden\n" +
                "Projet académique EMSI 2025\n\n" +
                "Cette application permet aux professeurs de marquer la présence, consulter les emplois du temps et gérer les étudiants.");
    }
}
