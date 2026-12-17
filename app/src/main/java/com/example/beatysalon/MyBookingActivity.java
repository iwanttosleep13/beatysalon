package com.example.beatysalon;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
public class MyBookingActivity extends AppCompatActivity {
    TextView textRecords;
    Button buttonCancel;
    Button buttonBack;

    FirebaseFirestore db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_booking);

        textRecords = findViewById(R.id.textRecords);
        buttonCancel = findViewById(R.id.buttonCancel);
        buttonBack = findViewById(R.id.buttonBack);

        db = FirebaseFirestore.getInstance();

        showBooking();
        checkBookingStillExists();

        buttonCancel.setOnClickListener(v -> cancelBooking());

        buttonBack.setOnClickListener(v -> finish());
    }
    private void showBooking() {
        SharedPreferences preferences =
                getSharedPreferences("booking", MODE_PRIVATE);
        String name = preferences.getString("name", "");
        String date = preferences.getString("date", "");
        String time = preferences.getString("time", "");
        String service = preferences.getString("service", "");

        if (name.isEmpty()) {
            textRecords.setText("У вас пока нет записей");
            buttonCancel.setEnabled(false);
        } else {
            textRecords.setText(
                    "Услуга: " + service +
                            "\nИмя: " + name +
                            "\nДата: " + date +
                            "\nВремя: " + time
            );

            buttonCancel.setEnabled(true);
        }
    }
    private void cancelBooking() {
        SharedPreferences preferences =
                getSharedPreferences("booking", MODE_PRIVATE);
        String id = preferences.getString("id", "");

        if (id.isEmpty()) {
            Toast.makeText(this,
                    "Запись не найдена",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        buttonCancel.setEnabled(false);

        DocumentReference bookingRef =
                db.collection("bookings").document(id);
        db.runTransaction(transaction -> {
            DocumentSnapshot bookingSnapshot =
                    transaction.get(bookingRef);
            if (!bookingSnapshot.exists()) {
                return false;
            }
            String slotId = bookingSnapshot.getString("slotId");
            DocumentReference slotRef = null;
            DocumentSnapshot slotSnapshot = null;
            if (slotId != null && !slotId.isEmpty()) {
                slotRef = db.collection("available_slots")
                        .document(slotId);

                slotSnapshot = transaction.get(slotRef);
            }
            if (slotRef != null && slotSnapshot != null
                    && slotSnapshot.exists()) {
                transaction.update(slotRef, "isBooked", false);
            }
            transaction.delete(bookingRef);
            return true;
        }).addOnSuccessListener(result -> {
            preferences.edit().clear().apply();
            textRecords.setText("У вас пока нет записей");
            buttonCancel.setEnabled(false);
            Toast.makeText(this,
                    result ? "Запись отменена. Время снова свободно!"
                            : "Эта запись уже отсутствует",
                    Toast.LENGTH_LONG).show();
        }).addOnFailureListener(e -> {
            buttonCancel.setEnabled(true);

            Toast.makeText(this,
                    "Ошибка отмены: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        });
    }
    private void checkBookingStillExists() {
        SharedPreferences preferences =
                getSharedPreferences("booking", MODE_PRIVATE);
        String id = preferences.getString("id", "");
        if (id.isEmpty()) {
            return;
        }
        db.collection("bookings")
                .document(id)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (!snapshot.exists()) {
                        preferences.edit().clear().apply();
                        showBooking();
                    }
                });
    }
}