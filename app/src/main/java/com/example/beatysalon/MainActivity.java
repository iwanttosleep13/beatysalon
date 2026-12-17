package com.example.beatysalon;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button buttonManicure;
    Button buttonPedicure;
    Button buttonAvailableDates;
    Button buttonRecords;
    Button buttonBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        buttonManicure = findViewById(R.id.buttonManicure);
        buttonPedicure = findViewById(R.id.buttonPedicure);
        buttonAvailableDates = findViewById(R.id.buttonAvailableDates);
        buttonRecords = findViewById(R.id.buttonRecords);
        buttonBack = findViewById(R.id.buttonBack);

        // Переход к записи на маникюр
        buttonManicure.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    BookingActivity.class
            );
            intent.putExtra("service", "Маникюр");
            startActivity(intent);
        });

        // Переход к записи на педикюр
        buttonPedicure.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    BookingActivity.class
            );
            intent.putExtra("service", "Педикюр");
            startActivity(intent);
        });

        // Переход к свободным окнам
        buttonAvailableDates.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AvailableDatesActivity.class
            );
            startActivity(intent);
        });

        // Переход к своим записям
        buttonRecords.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    MyBookingActivity.class
            );
            startActivity(intent);
        });

        // Возврат на предыдущий экран
        buttonBack.setOnClickListener(v -> finish());
    }
}