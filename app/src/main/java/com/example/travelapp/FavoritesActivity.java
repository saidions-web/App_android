package com.example.travelapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FavoritesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private HotelAdapter adapter;
    private ArrayList<Hotel> favoriteHotelList = new ArrayList<>();
    private BottomNavigationView bottomNav;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private TextView tvTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        Log.d("FavoritesActivity", "=== onCreate START ===");

        try {
            mAuth = FirebaseAuth.getInstance();
            db = FirebaseFirestore.getInstance();

            if (mAuth.getCurrentUser() == null) {
                Toast.makeText(this, "Non connecté - Redirection", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return;
            }

            recyclerView = findViewById(R.id.favoriteRecycler);
            tvTitle = findViewById(R.id.tvTitle);
            bottomNav = findViewById(R.id.bottomNav);

            tvTitle.setText("Mes Favoris");
            Log.d("FavoritesActivity", "UI init OK");


            adapter = new HotelAdapter(this, new HashMap<>());
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            recyclerView.setAdapter(adapter);
            Log.d("FavoritesActivity", "Adapter init OK");

            loadFavorites();
            setupBottomMenu();

            Log.d("FavoritesActivity", "=== onCreate END ===");
        } catch (Exception e) {
            Log.e("FavoritesActivity", "CRASH: " + e.getMessage(), e);
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void loadFavorites() {
        Log.d("FavoritesActivity", "loadFavorites START");
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId).get()
                .addOnSuccessListener(doc -> {
                    @SuppressWarnings("unchecked")
                    List<String> favIds = (List<String>) doc.get("favorites");
                    if (favIds == null || favIds.isEmpty()) {
                        tvTitle.setText("Aucun favori pour l'instant");
                        adapter.setHotels(new ArrayList<>(), new HashMap<>());
                        return;
                    }

                    favoriteHotelList.clear();
                    Map<String, Boolean> favMap = new HashMap<>();

                    for (String hotelId : favIds) {
                        db.collection("hotels").document(hotelId).get()
                                .addOnSuccessListener(hotelDoc -> {
                                    Hotel h = hotelDoc.toObject(Hotel.class);
                                    if (h != null) {
                                        h.setId(hotelId);
                                        favoriteHotelList.add(h);//ajout dans la liste
                                        favMap.put(hotelId, true);
                                        adapter.setHotels(favoriteHotelList, favMap);  // Refresh avec Map true
                                        Log.d("FavoritesActivity", "Favori ajouté (rempli): " + h.getName());
                                    }
                                })
                                .addOnFailureListener(e -> Log.e("FavoritesActivity", "Erreur fetch hôtel " + hotelId + ": " + e.getMessage()));
                    }
                    Log.d("FavoritesActivity", "Array chargés: " + favIds.size());
                })
                .addOnFailureListener(e -> {
                    Log.e("FavoritesActivity", "Erreur load: " + e.getMessage(), e);
                    Toast.makeText(this, "Erreur chargement favoris", Toast.LENGTH_SHORT).show();
                });
    }

    private void setupBottomMenu() {
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_favoris) return true;
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                finish();
                return true;
            }
            if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }


            return false;
        });
        bottomNav.setSelectedItemId(R.id.nav_favoris);
    }
}