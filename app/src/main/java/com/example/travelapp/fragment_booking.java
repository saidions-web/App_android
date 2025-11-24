package com.example.travelapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class fragment_booking extends Fragment {

    public fragment_booking() {
        // Constructeur vide obligatoire
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        // Crée la vue
        View view = inflater.inflate(R.layout.activity_fragment_booking, container, false);



        // Texte SKIP
        View skip = view.findViewById(R.id.skipText);
        if (skip != null) {
            skip.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).goToLastPage();
                }
            });
        }

        return view;
    }
}
