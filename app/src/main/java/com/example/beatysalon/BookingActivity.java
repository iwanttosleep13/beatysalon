package com.example.beatysalon;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
public class BookingActivity extends AppCompatActivity {
    EditText editName;
    Spinner spinnerDate;
    Spinner spinnerTime;
    Button buttonBooking;
    Button buttonBack;
    FirebaseFirestore db;
    List<Slot> allSlots = new ArrayList<>();
    List<Slot> selectedDateSlots = new ArrayList<>();
    List<String> dates = new ArrayList<>();
    boolean slotsLoaded = false;
    static class Slot {
        String id;
        String date;
        String time;

        Slot(String id, String date, String time) {
            this.id = id;
            this.date = date;
            this.time = time;
        }
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        editName = findViewById(R.id.editName);
        spinnerDate = findViewById(R.id.spinnerDate);
        spinnerTime = findViewById(R.id.spinnerTime);
        buttonBooking = findViewById(R.id.buttonBooking);
        buttonBack = findViewById(R.id.buttonBack);
        db = FirebaseFirestore.getInstance();
        String service = getIntent().getStringExtra("service");
        if (service == null) {
            service = "";
        }

        final String serviceName = service;

        buttonBooking.setEnabled(false);

        loadAvailableSlots();

        spinnerDate.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            android.view.View view,
                            int position,
                            long id) {

                        if (position > 0) {
                            showTimes(dates.get(position - 1));
                        } else {
                            selectedDateSlots.clear();
                            updateTimeSpinner();
                        }
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                });

        buttonBooking.setOnClickListener(v -> {

            String name = editName.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(this,
                        "Введите имя",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            if (!slotsLoaded || spinnerDate.getSelectedItemPosition() == 0
                    || spinnerTime.getSelectedItemPosition() == 0) {
                Toast.makeText(this,
                        "Выберите дату и время",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            int timePosition = spinnerTime.getSelectedItemPosition() - 1;

            if (timePosition < 0 || timePosition >= selectedDateSlots.size()) {
                Toast.makeText(this,
                        "Выберите свободное время",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            Slot selectedSlot = selectedDateSlots.get(timePosition);

            buttonBooking.setEnabled(false);

            DocumentReference slotRef =
                    db.collection("available_slots").document(selectedSlot.id);

            DocumentReference bookingRef =
                    db.collection("bookings").document();

            Map<String, Object> bookingData = new HashMap<>();
            bookingData.put("service", serviceName);
            bookingData.put("name", name);
            bookingData.put("date", selectedSlot.date);
            bookingData.put("time", selectedSlot.time);
            bookingData.put("slotId", selectedSlot.id);

            db.runTransaction(transaction -> {

                DocumentSnapshot slotDocument = transaction.get(slotRef);

                if (!slotDocument.exists()
                        || !Boolean.FALSE.equals(slotDocument.getBoolean("isBooked"))) {

                    throw new FirebaseFirestoreException(
                            "Это время уже занято. Выберите другое.",
                            FirebaseFirestoreException.Code.ABORTED);
                }

                transaction.update(slotRef, "isBooked", true);
                transaction.set(bookingRef, bookingData);

                return null;

            }).addOnSuccessListener(result -> {

                SharedPreferences preferences =
                        getSharedPreferences("booking", MODE_PRIVATE);
                preferences.edit()
                        .putString("id", bookingRef.getId())
                        .putString("service", serviceName)
                        .putString("name", name)
                        .putString("date", selectedSlot.date)
                        .putString("time", selectedSlot.time)
                        .apply();

                Toast.makeText(this,
                        "Вы успешно записались!",
                        Toast.LENGTH_SHORT).show();
                finish();

            }).addOnFailureListener(e -> {

                buttonBooking.setEnabled(true);

                Toast.makeText(this,
                        "Не удалось записаться: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
                loadAvailableSlots();
            });
        });

        buttonBack.setOnClickListener(v -> finish());
    }
    private void loadAvailableSlots() {

        slotsLoaded = false;
        buttonBooking.setEnabled(false);
        db.collection("available_slots")
                .whereEqualTo("isBooked", false)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    allSlots.clear();
                    dates.clear();
                    Set<String> uniqueDates = new HashSet<>();
                    for (DocumentSnapshot document : querySnapshot) {
                        String date = document.getString("date");
                        String time = document.getString("time");
                        if (date != null && time != null) {
                            Slot slot = new Slot(
                                    document.getId(),
                                    date,
                                    time
                            );
                            allSlots.add(slot);
                            uniqueDates.add(date);
                        }
                    }
                    dates.addAll(uniqueDates);
                    java.util.Collections.sort(dates);
                    List<String> dateItems = new ArrayList<>();
                    dateItems.add("Выберите дату");
                    dateItems.addAll(dates);
                    ArrayAdapter<String> dateAdapter =
                            new ArrayAdapter<>(
                                    this,
                                    android.R.layout.simple_spinner_item,
                                    dateItems
                            );
                    dateAdapter.setDropDownViewResource(
                            android.R.layout.simple_spinner_dropdown_item);
                    spinnerDate.setAdapter(dateAdapter);
                    selectedDateSlots.clear();
                    updateTimeSpinner();
                    slotsLoaded = true;
                    if (allSlots.isEmpty()) {
                        Toast.makeText(this,
                                "Пока нет свободных окон",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        buttonBooking.setEnabled(true);
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this,
                            "Ошибка загрузки дат: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
    private void showTimes(String date) {
        selectedDateSlots.clear();
        for (Slot slot : allSlots) {
            if (slot.date.equals(date)) {
                selectedDateSlots.add(slot);
            }
        }
        java.util.Collections.sort(
                selectedDateSlots,
                (a, b) -> a.time.compareTo(b.time)
        );

        updateTimeSpinner();
    }
    private void updateTimeSpinner() {
        List<String> timeItems = new ArrayList<>();
        timeItems.add("Выберите время");
        for (Slot slot : selectedDateSlots) {
            timeItems.add(slot.time);
        }
        ArrayAdapter<String> timeAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        timeItems
                );
        timeAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerTime.setAdapter(timeAdapter);
    }
}