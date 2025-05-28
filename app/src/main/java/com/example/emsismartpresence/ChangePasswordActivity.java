package com.example.emsismartpresence;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class ChangePasswordActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        EditText newPassword = findViewById(R.id.newPassword);
        Button btnConfirm = findViewById(R.id.btnConfirm);

        btnConfirm.setOnClickListener(v -> {
            String pwd = newPassword.getText().toString();
            if (pwd.length() < 6) {
                Toast.makeText(this, "Mot de passe trop court", Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseAuth.getInstance().getCurrentUser().updatePassword(pwd)
                    .addOnSuccessListener(aVoid ->
                            Toast.makeText(this, "Mot de passe modifié", Toast.LENGTH_SHORT).show()
                    )
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });
    }
}
