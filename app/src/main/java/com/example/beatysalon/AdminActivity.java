package com.example.beatysalon;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AdminActivity extends AppCompatActivity {

    Button buttonBack;
    Button buttonAddTime;
    Button buttonDeleteTime;
    Button buttonBookings;

    FirebaseFirestore db;

    static class Slot {
        String id;
        String date;
        String time;

        Slot(String id, String date, String time) {
            this.id = id;
            this.date = date;
            this.time = time;
        }

        String getText() {
            return date + " — " + time;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        db = FirebaseFirestore.getInstance();

        buttonBack = findViewById(R.id.buttonBack);
        buttonAddTime = findViewById(R.id.buttonAddTime);
        buttonDeleteTime = findViewById(R.id.buttonDeleteTime);
        buttonBookings = findViewById(R.id.buttonBookings);

        buttonBack.setOnClickListener(v -> finish());

        buttonAddTime.setOnClickListener(v -> showAddTimeDialog());

        buttonDeleteTime.setOnClickListener(v -> showDeleteTimeDialog());

        buttonBookings.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminActivity.this,
                    AdminBookingsActivity.class
            );
            startActivity(intent);
        });
    }

    private void showAddTimeDialog() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 10, 40, 0);

        EditText dateInput = new EditText(this);
        dateInput.setHint("Дата, например 2.11.2026");
        dateInput.setInputType(InputType.TYPE_CLASS_DATETIME
                | InputType.TYPE_DATETIME_VARIATION_DATE);

        EditText timeInput = new EditText(this);
        timeInput.setHint("Время, например 7:00");
        timeInput.setInputType(InputType.TYPE_CLASS_DATETIME
                | InputType.TYPE_DATETIME_VARIATION_TIME);

        layout.addView(dateInput);
        layout.addView(timeInput);

        new AlertDialog.Builder(this)
                .setTitle("Добавить свободное время")
                .setView(layout)
                .setPositiveButton("Добавить", (dialog, which) -> {

                    String enteredDate = dateInput.getText().toString().trim();
                    String enteredTime = timeInput.getText().toString().trim();

                    String date = normalizeDate(enteredDate);
                    String time = normalizeTime(enteredTime);

                    if (date == null) {
                        Toast.makeText(this,
                                "Введите правильную дату, например 2.11.2026",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    if (time == null) {
                        Toast.makeText(this,
                                "Введите правильное время, например 7:00",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    checkAndAddSlot(date, time);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private String normalizeDate(String value) {

        String[] formats = {
                "d.M.yy",
                "dd.MM.yy",
                "d.M.yyyy",
                "dd.MM.yyyy"
        };

        for (String format : formats) {

            SimpleDateFormat sdf =
                    new SimpleDateFormat(format, Locale.getDefault());

            sdf.setLenient(false);

            try {
                Date parsedDate = sdf.parse(value);

                if (parsedDate != null) {
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(parsedDate);

                    int year = calendar.get(Calendar.YEAR);

                    if (year < 2026) {
                        continue;
                    }

                    SimpleDateFormat output =
                            new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());

                    return output.format(parsedDate);
                }

            } catch (ParseException ignored) {
            }
        }

        return null;
    }

    private String normalizeTime(String value) {

        if (!value.matches("\\d{1,2}:\\d{2}")) {
            return null;
        }

        String[] parts = value.split(":");

        int hour = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);

        if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
            return null;
        }

        return String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
    }

    private void checkAndAddSlot(String date, String time) {

        db.collection("available_slots")
                .whereEqualTo("date", date)
                .whereEqualTo("time", time)
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    if (!querySnapshot.isEmpty()) {
                        Toast.makeText(this,
                                "Это время уже добавлено на выбранную дату",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Map<String, Object> data = new HashMap<>();
                    data.put("date", date);
                    data.put("time", time);
                    data.put("isBooked", false);

                    db.collection("available_slots")
                            .add(data)
                            .addOnSuccessListener(documentReference -> {

                                Toast.makeText(this,
                                        "Свободное время добавлено!",
                                        Toast.LENGTH_SHORT).show();

                            })
                            .addOnFailureListener(e -> {

                                Toast.makeText(this,
                                        "Ошибка сохранения: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this,
                            "Ошибка проверки: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void showDeleteTimeDialog() {

        db.collection("available_slots")
                .whereEqualTo("isBooked", false)
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    List<Slot> slots = new ArrayList<>();

                    for (DocumentSnapshot document : querySnapshot) {

                        String date = document.getString("date");
                        String time = document.getString("time");

                        if (date != null && time != null) {
                            slots.add(new Slot(
                                    document.getId(),
                                    date,
                                    time
                            ));
                        }
                    }

                    if (slots.isEmpty()) {
                        Toast.makeText(this,
                                "Свободного времени пока нет",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String[] items = new String[slots.size()];

                    for (int i = 0; i < slots.size(); i++) {
                        items[i] = slots.get(i).getText();
                    }

                    new AlertDialog.Builder(this)
                            .setTitle("Выберите время для удаления")
                            .setItems(items, (dialog, which) -> {

                                Slot chosen = slots.get(which);

                                new AlertDialog.Builder(this)
                                        .setTitle("Удалить?")
                                        .setMessage(chosen.getText())
                                        .setPositiveButton("Удалить",
                                                (d, w) -> deleteSlot(chosen))
                                        .setNegativeButton("Отмена", null)
                                        .show();
                            })
                            .setNeutralButton("Удалить все", (dialog, which) ->
                                    confirmDeleteAll())
                            .setNegativeButton("Закрыть", null)
                            .show();
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this,
                            "Ошибка загрузки: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void deleteSlot(Slot slot) {

        db.collection("available_slots")
                .document(slot.id)
                .get()
                .addOnSuccessListener(document -> {

                    if (!document.exists()
                            || !Boolean.FALSE.equals(
                            document.getBoolean("isBooked"))) {

                        Toast.makeText(this,
                                "Это время уже занято или удалено",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    document.getReference()
                            .delete()
                            .addOnSuccessListener(unused -> {

                                Toast.makeText(this,
                                        "Время удалено",
                                        Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {

                                Toast.makeText(this,
                                        "Ошибка удаления: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this,
                            "Ошибка проверки: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void confirmDeleteAll() {

        new AlertDialog.Builder(this)
                .setTitle("Удалить всё свободное время?")
                .setMessage("Занятые окна останутся в базе.")
                .setPositiveButton("Да", (dialog, which) ->
                        deleteAllFreeSlots())
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void deleteAllFreeSlots() {

        db.collection("available_slots")
                .whereEqualTo("isBooked", false)
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    if (querySnapshot.isEmpty()) {
                        Toast.makeText(this,
                                "Свободного времени нет",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    WriteBatch batch = db.batch();

                    for (DocumentSnapshot document : querySnapshot) {
                        batch.delete(document.getReference());
                    }

                    batch.commit()
                            .addOnSuccessListener(unused -> {

                                Toast.makeText(this,
                                        "Всё свободное время удалено",
                                        Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {

                                Toast.makeText(this,
                                        "Ошибка удаления: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this,
                            "Ошибка загрузки: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
