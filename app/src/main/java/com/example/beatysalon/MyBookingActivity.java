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
                .setTitle(getString(R.string.ui_32b1adc0f0)).setMessage(getString(R.string.ui_400be770bb))
                .setPositiveButton(getString(R.string.ui_d5e3f6c438),(d,w) -> cancel())
                .setNegativeButton(getString(R.string.ui_1a9fb1f3cf),null).show());
    }
    @Override protected void onResume() { super.onResume(); load(); }

    private void load() {
        String id = prefs.getString("id","");
        if (id.isEmpty()) { empty(); return; }
        cancel.setEnabled(false); records.setText(getString(R.string.ui_149c088bf1));
        model.load(id).addOnSuccessListener(this, b -> {
            if (b == null) { prefs.edit().clear().apply(); empty(); return; }
            show(b);
        }).addOnFailureListener(this,e -> {
            records.setText(getString(R.string.ui_d1e50b8c62));
            cancel.setEnabled(true);
        });
    }

    private void show(BookingRecord b) {
        records.setText(getString(R.string.ui_60de379410)+b.service+getString(R.string.ui_6a9a1e08d5)+b.name+getString(R.string.ui_76ace56a19)+b.date+getString(R.string.ui_d997dd55d9)+b.time);
        cancel.setEnabled(true);
    }

    private void empty() { records.setText(getString(R.string.ui_e9de2c0e67)); cancel.setEnabled(false); }

    private void cancel() {
        String id = prefs.getString("id","");
        if (id.isEmpty()) { empty(); return; }
        cancel.setEnabled(false);
        model.cancel(id).addOnSuccessListener(result -> {
            prefs.edit().clear().apply();
            if (!isDestroyed()) { empty(); Toast.makeText(this,getString(R.string.ui_1b1eeac9e9),Toast.LENGTH_SHORT).show(); }
        }).addOnFailureListener(this,e -> {
            cancel.setEnabled(true); Toast.makeText(this,getString(R.string.ui_784e0181c8),Toast.LENGTH_LONG).show();
        });
    }
}
