package com.example.beatysalon;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.beatysalon.data.TimeSlot;
import com.example.beatysalon.ui.AvailabilityViewModel;

/** Chronological view of free appointments. */
public class AvailableDatesActivity extends AppCompatActivity {
    private TextView content;
    private AvailabilityViewModel model;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_available_dates);
        content = findViewById(R.id.textAvailableDates);
        model = new ViewModelProvider(this).get(AvailabilityViewModel.class);
        findViewById(R.id.buttonBack).setOnClickListener(v -> finish());
    }
    @Override protected void onResume() {
        super.onResume();
        content.setText("Загрузка свободных окон...");
        model.load().addOnSuccessListener(this, slots -> {
            if (slots.isEmpty()) { content.setText("Пока нет свободных окон"); return; }
            StringBuilder text = new StringBuilder("Свободные даты и время:\n\n");
            for (TimeSlot slot : slots) text.append("• ").append(slot).append("\n");
            content.setText(text.toString());
        }).addOnFailureListener(this, e -> content.setText("Не удалось загрузить свободные окна"));
    }
}
