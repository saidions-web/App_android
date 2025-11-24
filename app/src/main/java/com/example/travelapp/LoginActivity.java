package com.example.travelapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private TextInputEditText etEmail, etPassword;
    private Button btnLogin;
    private ProgressBar progressBar;
    private TextView tvRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);


        mAuth = FirebaseAuth.getInstance();//recupere l instance de auth
        db = FirebaseFirestore.getInstance();//recupere linstance de firebase store

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegisterLink);
        progressBar = findViewById(R.id.progressBar);
        //si user est deja connecte
        if (mAuth.getCurrentUser() != null) {
            fetchUserDataAndGoHome();
        }

        btnLogin.setOnClickListener(v -> loginUser());
        tvRegister.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void loginUser() {
        //recuperer les champs
        String email = etEmail.getText().toString().trim();//trim:suppression des espaces
        String password = etPassword.getText().toString().trim();
//validation des champs
        if(email.isEmpty() || password.isEmpty() || password.length() < 6) {
            Toast.makeText(this, "Vérifiez email et mot de passe (min 6 chars)", Toast.LENGTH_SHORT).show();
            return;
        }
//chargement
        progressBar.setVisibility(View.VISIBLE);
        //desactiver le bouton
        btnLogin.setEnabled(false);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    btnLogin.setEnabled(true);

                    if(task.isSuccessful()) {
                        fetchUserDataAndGoHome();
                    } else {
                        Toast.makeText(this, "Erreur Auth: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
//recupere les donnes d user
    private void fetchUserDataAndGoHome() {
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId)
                .get()
                .addOnSuccessListener(document -> {
                    if(document.exists()){
                        String email = document.getString("email");
                        // Tu peux utiliser l’email dans ton app
                    }
                    startActivity(new Intent(this, HomeActivity.class));
                    finish();
                })
               ;
    }
}
