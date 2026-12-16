package com.example.beatysalon;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminBookingsActivity extends AppCompatActivity {

    LinearLayout container;
    Button buttonBack;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_bookings);

        container = findViewById(R.id.containerBookings);
        buttonBack = findViewById(R.id.buttonBack);

        db = FirebaseFirestore.getInstance();

        buttonBack.setOnClickListener(v -> finish());

        loadBookings();
    }

    private void loadBookings() {

        container.removeAllViews();

        db.collection("bookings")
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (snapshot.isEmpty()) {

                        TextView empty = new TextView(this);
                        empty.setText("Записей пока нет");
                        empty.setTextColor(Color.WHITE);
                        empty.setTextSize(18);
                        empty.setGravity(Gravity.CENTER);

                        container.addView(empty);
                        return;
                    }

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        addRow(doc);
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(
                        this,
                        "Не удалось загрузить записи: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
    }

    private void addRow(DocumentSnapshot doc) {

        String text =
                "Услуга: " + value(doc, "service") +
                        "\nИмя: " + value(doc, "name") +
                        "\nДата: " + value(doc, "date") +
                        "\nВремя: " + value(doc, "time");

        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setTextColor(Color.WHITE);
        textView.setTextSize(18);
        textView.setPadding(0, 20, 0, 8);

        Button deleteButton = new Button(this);
        deleteButton.setText("Удалить");
        deleteButton.setTextColor(Color.WHITE);
        deleteButton.setBackgroundTintList(
                ColorStateList.valueOf(getColor(R.color.fiol))
        );

        deleteButton.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Удалить запись?")
                        .setMessage(text)
                        .setPositiveButton("Удалить", (dialog, which) ->
                                deleteBooking(doc, deleteButton))
                        .setNegativeButton("Отмена", null)
                        .show()
        );

        container.addView(textView);
        container.addView(deleteButton);
    }

    private void deleteBooking(DocumentSnapshot doc, Button deleteButton) {

        deleteButton.setEnabled(false);

        DocumentReference bookingRef = doc.getReference();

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

            if (result) {
                Toast.makeText(this,
                        "Запись удалена, время освобождено!",
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this,
                        "Эта запись уже удалена",
                        Toast.LENGTH_SHORT).show();
            }

            loadBookings();

        }).addOnFailureListener(e -> {

            deleteButton.setEnabled(true);

            Toast.makeText(this,
                    "Ошибка удаления: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        });
    }

    private String value(DocumentSnapshot doc, String field) {

        String result = doc.getString(field);

        return result == null ? "" : result;
    }
}