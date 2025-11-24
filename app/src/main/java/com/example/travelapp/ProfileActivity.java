package com.example.travelapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvName, tvEmail, tvReservationsCount;
    private Button btnLogout, btnViewReservations;
    private CardView cardReservations;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // UI init (sans favoris)
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvReservationsCount = findViewById(R.id.tvReservationsCount);
        btnLogout = findViewById(R.id.btnLogout);
        cardReservations = findViewById(R.id.cardReservations);

        // Check auth
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Non connecté - Redirection", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        loadUserProfile();
        setupButtons();
    }

    private void loadUserProfile() {
        Log.d("ProfileActivity", "loadUserProfile START");
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String name = doc.getString("name");
                        String email = doc.getString("email");
                        if (name != null && email != null) {
                            tvName.setText(name);
                            tvEmail.setText(email);

                            // Compteur réservations (query subcollection)
                            loadReservationsCount(userId);
                        }
                    } else {
                        tvName.setText("Profil incomplet");
                        tvEmail.setText("Vérifiez votre inscription");
                    }
                    Log.d("ProfileActivity", "Profil chargé OK");
                })
                .addOnFailureListener(e -> {
                    Log.e("ProfileActivity", "Erreur load profil: " + e.getMessage());
                    Toast.makeText(this, "Erreur chargement profil", Toast.LENGTH_SHORT).show();
                });
    }

    private void loadReservationsCount(String userId) {
        db.collection("users").document(userId).collection("reservations").get()
                .addOnSuccessListener(querySnapshot -> {
                    int resCount = querySnapshot.size();
                    tvReservationsCount.setText(String.valueOf(resCount));
                    cardReservations.setVisibility(resCount > 0 ? View.VISIBLE : View.GONE);
                    Log.d("ProfileActivity", "Réservations comptées: " + resCount);
                })
                .addOnFailureListener(e -> {
                    Log.e("ProfileActivity", "Erreur count réservations: " + e.getMessage());
                    tvReservationsCount.setText("Erreur");
                });
    }

    private void setupButtons() {
        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Toast.makeText(this, "Déconnexion réussie", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });


    }
}