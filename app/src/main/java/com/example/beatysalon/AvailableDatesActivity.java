package com.example.beatysalon;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AvailableDatesActivity extends AppCompatActivity {

    private TextView textAvailableDates;
    private Button buttonBack;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_available_dates);

        textAvailableDates = findViewById(R.id.textAvailableDates);
        buttonBack = findViewById(R.id.buttonBack);

        db = FirebaseFirestore.getInstance();

        buttonBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAvailableDates();
    }

    private void loadAvailableDates() {

        textAvailableDates.setText("Загрузка свободных окон...");

        db.collection("available_slots")
                .whereEqualTo("isBooked", false)
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    List<String> slots = new ArrayList<>();

                    for (DocumentSnapshot document : querySnapshot) {

                        String date = document.getString("date");
                        String time = document.getString("time");

                        if (date != null && time != null) {
                            slots.add(date + " — " + time);
                        }
                    }

                    Collections.sort(slots);

                    if (slots.isEmpty()) {
                        textAvailableDates.setText(
                                "Пока нет свободных окон.\nМастер ещё не добавил даты."
                        );
                    } else {

                        StringBuilder result = new StringBuilder();

                        result.append("Свободные даты и время:\n\n");

                        for (String slot : slots) {
                            result.append("• ")
                                    .append(slot)
                                    .append("\n");
                        }

                        textAvailableDates.setText(result.toString());
                    }
                })
                .addOnFailureListener(e -> {

                    textAvailableDates.setText(
                            "Не удалось загрузить свободные окна.\n"
                                    + e.getMessage()
                    );
                });
    }
}