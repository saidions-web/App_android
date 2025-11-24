package com.example.travelapp;  // Votre package

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;  // Pour debug logs
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;
import androidx.fragment.app.Fragment;

public class fragment_travel_vacation extends Fragment {

    private static final String TAG = "TravelVacationFrag";  // Pour logs

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_fragment_travel_vacation, container, false);

        // Trouver le bouton (debug si null)
        Button btnGetStarted = view.findViewById(R.id.btnstart);
        if (btnGetStarted == null) {
            Log.e(TAG, "Bouton Get Started non trouvé ! Vérifiez ID dans XML.");
            Toast.makeText(getContext(), "Erreur : Bouton manquant", Toast.LENGTH_SHORT).show();
            return view;
        }

        // Écouteur avec debug
        btnGetStarted.setOnClickListener(v -> {
            Log.d(TAG, "Clic sur Get Started détecté !");
            Toast.makeText(getContext(), "Redirection vers Login...", Toast.LENGTH_SHORT).show();

            // Vérifier si l'Activity hôte est attachée
            if (getActivity() == null) {
                Log.e(TAG, "getActivity() est null - Fragment non attaché.");
                return;
            }

            // Lancer LoginActivity
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            startActivity(intent);
            getActivity().finish();  // Ferme l'onboarding
        });



        Log.d(TAG, "Fragment chargé avec succès.");
        return view;
    }
}