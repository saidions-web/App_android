package com.example.travelapp;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.PorterDuff;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.RatingBar;


import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HotelAdapter extends RecyclerView.Adapter<HotelAdapter.HotelViewHolder> {

    private Context context;
    private ArrayList<Hotel> displayList = new ArrayList<>();
    private Map<String, Boolean> favoritesMap;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String userId;

    private static final Map<String, Integer> imageMap = new HashMap<>();
    static {
        imageMap.put("hotell", R.drawable.hotell);
        imageMap.put("hotel", R.drawable.hotel);
        imageMap.put("hotel_ham", R.drawable.hotel_ham);
        imageMap.put("hotel_djerb", R.drawable.hotel_djerb);


    }

    public HotelAdapter(Context context, Map<String, Boolean> favoritesMap) {
        this.context = context;
        this.db = FirebaseFirestore.getInstance();
        this.mAuth = FirebaseAuth.getInstance();
        this.userId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;
        this.favoritesMap = favoritesMap != null ? favoritesMap : new HashMap<>();
    }

    @Override
    public HotelViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.hotel_item, parent, false);
        return new HotelViewHolder(view);
    }

    @Override
    public void onBindViewHolder(HotelViewHolder holder, int position) {
        Hotel hotel = displayList.get(position);

        holder.tvName.setText(hotel.getName());
        holder.tvCity.setText(hotel.getCity());
        if (holder.ratingStars != null) {
            holder.ratingStars.setRating(hotel.getStars());
        }

// Description expandable
        setupExpandableDescription(holder, hotel.getDescription());

// Gestion image hôtel
        String imgName = hotel.getImageUrl();
        Integer resId = imageMap.get(imgName != null ? imgName.trim().toLowerCase() : "");
        if (resId != null) {
            holder.imgHotel.setImageResource(resId);
        } else {
            holder.imgHotel.setImageResource(R.drawable.hotell); // fallback
            Log.w("HotelAdapter", "Image non trouvée pour " + hotel.getName() + ", fallback appliqué.");
        }

// Prix
        if (holder.chipPrice != null) {
            double priceValue = hotel.getPriceAsDouble();
            if (priceValue > 0) {
                DecimalFormat df = new DecimalFormat("#.##");
                holder.chipPrice.setText(df.format(priceValue) + " DNT");
                holder.chipPrice.setChipBackgroundColor(ColorStateList.valueOf(context.getResources().getColor(R.color.green_success, null)));
            } else {
                holder.chipPrice.setText("Prix sur demande");
                holder.chipPrice.setChipBackgroundColor(ColorStateList.valueOf(context.getResources().getColor(R.color.gray_light, null)));
            }
        }

// Favoris
        setupFavoriteButton(holder.btnFavorite, hotel);

// Réservation
        holder.btnReserve.setOnClickListener(v -> {
            Intent intent = new Intent(context, reservationActivity.class);
            intent.putExtra("hotelId", hotel.getId());
            intent.putExtra("hotelName", hotel.getName());
            context.startActivity(intent);
        });

    }

    private void setupExpandableDescription(HotelViewHolder holder, String desc) {
        holder.tvDesc.setText(desc != null ? desc : "");
        if (desc == null || desc.length() <= 100) {
            holder.btnExpandDesc.setVisibility(View.GONE);
            holder.tvDesc.setMaxLines(Integer.MAX_VALUE);
        } else {
            holder.btnExpandDesc.setVisibility(View.VISIBLE);
            holder.tvDesc.setMaxLines(3);
            holder.tvDesc.setEllipsize(TextUtils.TruncateAt.END);
            holder.btnExpandDesc.setOnClickListener(v -> {
                if (holder.tvDesc.getMaxLines() == 3) {
                    holder.tvDesc.setMaxLines(Integer.MAX_VALUE);
                    holder.btnExpandDesc.setText("Voir moins");
                } else {
                    holder.tvDesc.setMaxLines(3);
                    holder.btnExpandDesc.setText("Voir plus");
                }
            });
        }
    }

    private void setupFavoriteButton(ImageButton btnFavorite, Hotel hotel) {
        final boolean isFav = favoritesMap.getOrDefault(hotel.getId(), false);  // Final pour lambda

        // Définir l'icône selon l'état
        int iconRes = isFav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline;
        btnFavorite.setImageResource(iconRes);

        // Appliquer la teinte de couleur (essentiel pour visibilité)
        int color = isFav ?
                ContextCompat.getColor(context, R.color.favorite_filled) :  // Rouge pour rempli
                ContextCompat.getColor(context, R.color.favorite_outline);  // Gris pour vide
        btnFavorite.setColorFilter(color, PorterDuff.Mode.SRC_IN);

        btnFavorite.setOnClickListener(v -> {
            if (userId == null) {
                Toast.makeText(context, "Connectez-vous pour ajouter aux favoris", Toast.LENGTH_SHORT).show();
                return;
            }
            toggleFavorite(hotel.getId(), !isFav);
        });
    }

    private void toggleFavorite(String hotelId, boolean add) {
        if (userId == null) {
            Toast.makeText(context, "Connectez-vous pour ajouter aux favoris", Toast.LENGTH_SHORT).show();
            return;
        }

        // Fetch user pour array actuel
        db.collection("users").document(userId).get()
                .addOnSuccessListener(doc -> {
                    @SuppressWarnings("unchecked")
                    List<String> currentFavorites = (List<String>) doc.get("favorites");
                    if (currentFavorites == null) currentFavorites = new ArrayList<>();

                    if (add && !currentFavorites.contains(hotelId)) {
                        currentFavorites.add(hotelId);
                    } else if (!add && currentFavorites.contains(hotelId)) {
                        currentFavorites.remove(hotelId);
                    }

                    // Update array dans doc user
                    Map<String, Object> updates = new HashMap<>();
                    updates.put("favorites", currentFavorites);

                    List<String> finalCurrentFavorites = currentFavorites;
                    db.collection("users").document(userId).update(updates)
                            .addOnSuccessListener(a -> {
                                favoritesMap.put(hotelId, add);
                                notifyDataSetChanged();
                                Toast.makeText(context, add ? "Ajouté aux favoris !" : "Retiré des favoris", Toast.LENGTH_SHORT).show();
                                Log.d("HotelAdapter", "Array favoris updated: " + finalCurrentFavorites.size());
                            })
                            .addOnFailureListener(e -> {
                                Log.e("HotelAdapter", "Erreur update: " + e.getMessage(), e);
                                Toast.makeText(context, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e("HotelAdapter", "Erreur fetch user: " + e.getMessage(), e);
                    Toast.makeText(context, "Erreur chargement", Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public int getItemCount() {
        return displayList.size();
    }

    public void setHotels(ArrayList<Hotel> newList, Map<String, Boolean> favorites) {
        displayList.clear();
        if (newList != null) {
            displayList.addAll(newList);
        }
        if (favorites != null) {
            this.favoritesMap = favorites;
        }
        notifyDataSetChanged();
        Log.d("HotelAdapter", "setHotels - Nouvelle taille: " + displayList.size());
    }

    public static class HotelViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCity, tvDesc, btnExpandDesc;
        ImageView imgHotel;
        Chip chipPrice;
        ImageButton btnFavorite;
        Button btnReserve;
        RatingBar ratingStars;

        public HotelViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvHotelName);
            tvCity = itemView.findViewById(R.id.tvHotelCity);
            tvDesc = itemView.findViewById(R.id.tvHotelDesc);
            btnExpandDesc = itemView.findViewById(R.id.btnExpandDesc);
            imgHotel = itemView.findViewById(R.id.imgHotel);
            chipPrice = itemView.findViewById(R.id.chipPrice);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
            btnReserve = itemView.findViewById(R.id.btnReserve);
            ratingStars = itemView.findViewById(R.id.ratingStars);
        }
    }

}