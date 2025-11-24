package com.example.travelapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class fragment_travel_agency extends Fragment {

    public fragment_travel_agency() {
        // Constructeur vide obligatoire
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        // Assure-toi que ton layout s'appelle bien: fragment_travel_agency.xml
        View view = inflater.inflate(R.layout.activity_fragment_travel_agency, container, false);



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
