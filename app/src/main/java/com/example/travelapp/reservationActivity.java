package com.example.travelapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class reservationActivity extends AppCompatActivity {

    private TextInputEditText etArrivalDate, etDepartureDate, etNumPeople;
    private TextView tvHotelName, tvTotal;
    private Button btnConfirmReservation, btnCalculate;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String hotelId, hotelName;
    private double hotelPrice = 0.0;  // Prix par nuit
    private Calendar arrivalCal, departureCal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Récupérer extras
        hotelId = getIntent().getStringExtra("hotelId");
        hotelName = getIntent().getStringExtra("hotelName");

        // Init UI
        tvHotelName = findViewById(R.id.tvHotelName);
        etArrivalDate = findViewById(R.id.etArrivalDate);
        etDepartureDate = findViewById(R.id.etDepartureDate);
        etNumPeople = findViewById(R.id.etNumPeople);
        tvTotal = findViewById(R.id.tvTotal);
        btnConfirmReservation = findViewById(R.id.btnConfirmReservation);
        btnCalculate = findViewById(R.id.btnCalculate);

        tvHotelName.setText("Réservation pour " + (hotelName != null ? hotelName : "Hôtel"));

        // Calendriers pour dates
        arrivalCal = Calendar.getInstance();
        departureCal = Calendar.getInstance();
        departureCal.add(Calendar.DAY_OF_MONTH, 1);  // Départ = arrivée +1 jour par défaut

        // Fetch prix hôtel depuis Firestore
        loadHotelPrice();

        // DatePicker pour arrivée
        etArrivalDate.setOnClickListener(v -> showDatePicker(arrivalCal, etArrivalDate, true));

        // DatePicker pour départ
        etDepartureDate.setOnClickListener(v -> showDatePicker(departureCal, etDepartureDate, false));

        // Calcul auto sur changement
        TextWatcher textWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                calculateTotal();
            }
        };
        etDepartureDate.addTextChangedListener(textWatcher);
        etNumPeople.addTextChangedListener(textWatcher);

        // Bouton calcul manuel
        btnCalculate.setOnClickListener(v -> calculateTotal());

        // Bouton confirmer
        btnConfirmReservation.setOnClickListener(v -> confirmReservation());
    }

    private void loadHotelPrice() {
        if (hotelId == null) {
            Toast.makeText(this, "Erreur : Hôtel non trouvé", Toast.LENGTH_SHORT).show();
            return;
        }
        db.collection("hotels").document(hotelId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Hotel hotel = documentSnapshot.toObject(Hotel.class);
                        if (hotel != null) {
                            hotelPrice = hotel.getPriceAsDouble();
                            Toast.makeText(this, "Prix par nuit : " + hotelPrice + " DNT", Toast.LENGTH_SHORT).show();
                            calculateTotal();  // Calcul initial
                        }
                    } else {
                        Toast.makeText(this, "Hôtel non trouvé", Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("ReservationActivity", "Erreur fetch hôtel: " + e.getMessage());
                    Toast.makeText(this, "Erreur chargement prix", Toast.LENGTH_SHORT).show();
                });
    }

    private void showDatePicker(Calendar cal, TextInputEditText editText, boolean isArrival) {
        DatePickerDialog datePicker = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            cal.set(Calendar.YEAR, year);
            cal.set(Calendar.MONTH, month);
            cal.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateDateDisplay(editText, cal.getTime());
            if (isArrival) {
                // Assure départ > arrivée
                if (departureCal.before(cal)) {
                    departureCal.setTime(cal.getTime());
                    departureCal.add(Calendar.DAY_OF_MONTH, 1);
                    updateDateDisplay(etDepartureDate, departureCal.getTime());
                }
            }
            calculateTotal();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        datePicker.show();
    }

    private void updateDateDisplay(TextInputEditText editText, Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        editText.setText(sdf.format(date));
    }

    private void calculateTotal() {
        try {
            Date arrival = arrivalCal.getTime();
            Date departure = departureCal.getTime();
            long diffInMillis = departure.getTime() - arrival.getTime();
            long days = diffInMillis / (1000 * 60 * 60 * 24);  // Jours

            int numPeople = etNumPeople.getText().toString().isEmpty() ? 1 : Integer.parseInt(etNumPeople.getText().toString());
            double total = days * hotelPrice * numPeople;  // Par nuit × personnes

            tvTotal.setText(String.format("Total : %.2f DNT (%d jours, %d pers.)", total, days, numPeople));
        } catch (Exception e) {
            tvTotal.setText("Total : Erreur de calcul");
            Log.e("ReservationActivity", "Erreur calcul: " + e.getMessage());
        }
    }

    private void confirmReservation() {
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Connectez-vous d'abord", Toast.LENGTH_SHORT).show();
            return;
        }
        if (hotelPrice <= 0 || etNumPeople.getText().toString().isEmpty()) {
            Toast.makeText(this, "Remplissez tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        // Parse safe du total (au lieu de replaceAll risqué)
        double totalPrice;
        try {
            String totalText = tvTotal.getText().toString();
            Log.d("ReservationActivity", "Texte total avant parse: " + totalText);

            // Regex pour extraire le nombre (ex. : "123.45" de "Total : 123.45 DNT")
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("([0-9]+\\.?[0-9]*)");
            java.util.regex.Matcher matcher = pattern.matcher(totalText);
            if (matcher.find()) {
                totalPrice = Double.parseDouble(matcher.group(1));
            } else {
                totalPrice = 0.0;  // Fallback
                Log.w("ReservationActivity", "Impossible d'extraire total de: " + totalText);
            }
        } catch (NumberFormatException e) {
            totalPrice = 0.0;
            Log.e("ReservationActivity", "Erreur parse total: " + e.getMessage(), e);
            Toast.makeText(this, "Erreur calcul total - Utilisez valeur par défaut", Toast.LENGTH_SHORT).show();
        }

        // Créer objet réservation
        Reservation reservation = new Reservation(
                mAuth.getCurrentUser().getUid(),
                hotelId,
                hotelName,
                arrivalCal.getTime(),
                departureCal.getTime(),
                Integer.parseInt(etNumPeople.getText().toString()),
                totalPrice  // Utilise le total parsé safe
        );
        Log.d("ReservationActivity", "Objet Reservation créé avec total: " + totalPrice);

        // Sauvegarder en Firestore
        db.collection("users").document(mAuth.getCurrentUser().getUid())
                .collection("reservations").add(reservation)
                .addOnSuccessListener(documentReference -> {
                    Log.d("ReservationActivity", "Succès ! ID document: " + documentReference.getId());
                    Toast.makeText(this, "Réservation confirmée ! ID: " + documentReference.getId(), Toast.LENGTH_LONG).show();
                    finish();  // Retour Home
                })
                .addOnFailureListener(e -> {
                    Log.e("ReservationActivity", "Erreur sauvegarde Firestore: " + e.getMessage(), e);
                    Toast.makeText(this, "Erreur sauvegarde: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}