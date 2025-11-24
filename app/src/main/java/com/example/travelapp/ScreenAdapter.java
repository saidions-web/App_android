package com.example.travelapp;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class ScreenAdapter extends FragmentStateAdapter {

    // Constructeur
    public ScreenAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    // Retourne le Fragment correspondant à la position
    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new fragment_travel_agency();      // Premier écran
            case 1:
                return new fragment_booking();           // Deuxième écran
            case 2:
                return new fragment_travel_vacation();   // Troisième écran
            default:
                return new fragment_travel_agency();     // Sécurité
        }
    }

    // Nombre total de pages
    @Override
    public int getItemCount() {
        return 3;
    }
}
