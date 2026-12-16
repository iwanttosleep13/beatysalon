package com.example.beatysalon;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.beatysalon.data.BookingRecord;
import com.example.beatysalon.ui.MyBookingViewModel;

/** Displays live booking details and confirms cancellation. */
public class MyBookingActivity extends AppCompatActivity {
    private TextView records;
    private Button cancel;
    private MyBookingViewModel model;
    private SharedPreferences prefs;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_my_booking);
        records = findViewById(R.id.textRecords);
        cancel = findViewById(R.id.buttonCancel);
        prefs = getSharedPreferences("booking",MODE_PRIVATE);
        model = new ViewModelProvider(this).get(MyBookingViewModel.class);
        findViewById(R.id.buttonBack).setOnClickListener(v -> finish());
        cancel.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Отменить запись?").setMessage("Выбранное время освободится")
                .setPositiveButton("Отменить запись",(d,w) -> cancel())
                .setNegativeButton("Назад",null).show());
    }
    @Override protected void onResume() { super.onResume(); load(); }

    private void load() {
        String id = prefs.getString("id","");
        if (id.isEmpty()) { empty(); return; }
        cancel.setEnabled(false); records.setText("Загрузка записи...");
        model.load(id).addOnSuccessListener(this, b -> {
            if (b == null) { prefs.edit().clear().apply(); empty(); return; }
            show(b);
        }).addOnFailureListener(this,e -> {
            records.setText("Не удалось обновить запись. Проверьте подключение.");
            cancel.setEnabled(true);
        });
    }

    private void show(BookingRecord b) {
        records.setText("Услуга: "+b.service+"\nИмя: "+b.name+"\nДата: "+b.date+"\nВремя: "+b.time);
        cancel.setEnabled(true);
    }

    private void empty() { records.setText("У вас пока нет записей"); cancel.setEnabled(false); }

    private void cancel() {
        String id = prefs.getString("id","");
        if (id.isEmpty()) { empty(); return; }
        cancel.setEnabled(false);
        model.cancel(id).addOnSuccessListener(result -> {
            prefs.edit().clear().apply();
            if (!isDestroyed()) { empty(); Toast.makeText(this,"Запись отменена",Toast.LENGTH_SHORT).show(); }
        }).addOnFailureListener(this,e -> {
            cancel.setEnabled(true); Toast.makeText(this,"Ошибка отмены",Toast.LENGTH_LONG).show();
        });
    }
}
