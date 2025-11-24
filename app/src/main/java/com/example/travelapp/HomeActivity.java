package com.example.travelapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class HomeActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private HotelAdapter adapter;
    private ArrayList<Hotel> originalHotelList = new ArrayList<>();
    private EditText searchBar;
    private BottomNavigationView bottomNav;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private TextView tvWelcome;
    private ShapeableImageView btnLogout;
    private Map<String, Boolean> userFavorites = new HashMap<>();  // Favoris user

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Check auth synchrone
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Non connecté - Redirection", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // UI safe init
        recyclerView = findViewById(R.id.hotelRecycler);
        searchBar = findViewById(R.id.searchBar);
        bottomNav = findViewById(R.id.bottomNav);
        tvWelcome = findViewById(R.id.tvWelcome);
        btnLogout = findViewById(R.id.btnLogout);

        if (tvWelcome == null) {
            Toast.makeText(this, "Erreur layout - Vérifiez XML", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        tvWelcome.setText("Bienvenue !");

        // Adapter init avec favoris
        adapter = new HotelAdapter(this, userFavorites);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));//afficher une liste verticale.
        recyclerView.setAdapter(adapter);//Associe l’adapter au RecyclerView

        // Charge data (async)
        loadUserData();
        loadHotels();
        loadFavorites();
        setupSearch();
        setupBottomMenu();
        setupLogout();
    }

    private void loadUserData() {
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        RegisterActivity.User user = documentSnapshot.toObject(RegisterActivity.User.class);
                        if (user != null && user.name != null && !user.name.isEmpty()) {
                            tvWelcome.setText("Bienvenue, " + user.name + " !");
                        } else {
                            tvWelcome.setText("Bienvenue !");
                        }
                    } else {
                        tvWelcome.setText("Bienvenue !");
                    }
                })
                .addOnFailureListener(e -> {
                    tvWelcome.setText("Bienvenue !");
                    Toast.makeText(this, "Erreur profil: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void setupLogout() {
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                mAuth.signOut();
                Toast.makeText(this, "Déconnexion...", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            });
        }
    }

    private void loadHotels() {
        db.collection("hotels").get()
                .addOnSuccessListener(query -> {
                    originalHotelList.clear();
                    for (DocumentSnapshot doc : query) {
                        Hotel h = doc.toObject(Hotel.class);
                        if (h != null) {
                            h.setId(doc.getId());  // Ajout ID
                            originalHotelList.add(h);
                        }
                    }
                    // Appliquer le filtre actuel après chargement
                    applyFilter();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erreur hôtels: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    applyFilter();
                });
    }

    private void loadFavorites() {
        if (mAuth.getCurrentUser() == null) return;
        db.collection("users").document(mAuth.getCurrentUser().getUid())
                .collection("favorites").get()
                .addOnSuccessListener(query -> {
                    userFavorites.clear();
                    for (DocumentSnapshot doc : query) {
                        String hotelId = doc.getString("hotelId");
                        if (hotelId != null) {
                            userFavorites.put(hotelId, true);
                        }
                    }
                    // Refresh adapter si hôtels déjà chargés
                    if (adapter != null) {
                        adapter.setHotels(originalHotelList, userFavorites);
                    }
                })
                .addOnFailureListener(e -> {});
    }

    private void applyFilter() {
        if (searchBar == null || adapter == null) return;
        String query = searchBar.getText().toString().toLowerCase().trim();
        ArrayList<Hotel> toShow = new ArrayList<>();
        if (query.isEmpty()) {
            toShow.addAll(originalHotelList);
        } else {
            for (Hotel h : originalHotelList) {
                String name = h.getName() != null ? h.getName().toLowerCase() : "";
                String city = h.getCity() != null ? h.getCity().toLowerCase() : "";
                if (name.contains(query) || city.contains(query)) {
                    toShow.add(h);
                }
            }
        }
        adapter.setHotels(toShow, userFavorites);
    }

    private void setupSearch() {
        if (searchBar != null) {
            searchBar.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void afterTextChanged(Editable s) {}
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    applyFilter();
                }
            });
            applyFilter();
        }
    }

    private void setupBottomMenu() {
        if (bottomNav != null) {
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    return true;
                } else if (id == R.id.nav_favoris) {
                    startActivity(new Intent(this, FavoritesActivity.class));
                    return true;

                }else if (id == R.id.nav_profile) {
                    startActivity(new Intent(this, ProfileActivity.class));
                    return true;
                }
                else {
                    Toast.makeText(this, "Fonctionnalité en développement", Toast.LENGTH_SHORT).show();
                    return true;
                }
            });
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }
}