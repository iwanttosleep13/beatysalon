package com.example.beatysalon;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.beatysalon.data.*;
import com.example.beatysalon.ui.StatisticsViewModel;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Snapshot report from actual booking and slot documents, not sample numbers. */
public class StatisticsActivity extends AppCompatActivity {
    private StatisticsViewModel model;
    private TextView content;
    private Button refresh;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_statistics);
        model=new ViewModelProvider(this).get(StatisticsViewModel.class);
        content=findViewById(R.id.statisticsContent);refresh=findViewById(R.id.refreshStatistics);
        refresh.setOnClickListener(v->load());findViewById(R.id.buttonBack).setOnClickListener(v->finish());
        load();
    }
    private void load(){
        refresh.setEnabled(false);content.setText("Загрузка статистики...");
        model.bookings().addOnSuccessListener(this,records->model.slots()
                .addOnSuccessListener(this,slots->{show(records,slots);refresh.setEnabled(true);})
                .addOnFailureListener(this,e->error()))
                .addOnFailureListener(this,e->error());
    }
    private void error(){content.setText("Не удалось загрузить статистику");refresh.setEnabled(true);}
    private void show(List<BookingRecord> records,List<TimeSlot> slots){
        long booked=0;for(TimeSlot slot:slots)if(slot.booked)booked++;
        double occupancy=slots.isEmpty()?0:100.0*booked/slots.size();
        StringBuilder s=new StringBuilder("Всего активных записей: ").append(records.size())
                .append("\nВсего окон: ").append(slots.size()).append("\nСвободных: ").append(slots.size()-booked)
                .append("\nЗанятых: ").append(booked).append("\nЗанятость: ")
                .append(String.format(Locale.getDefault(),"%.1f%%",occupancy)).append("\n\nЗаписи по услугам:\n");
        Map<String,Integer> groups=model.byService(records);
        if(groups.isEmpty())s.append("Записей пока нет");
        for(Map.Entry<String,Integer> item:groups.entrySet())s.append(item.getKey()).append(": ").append(item.getValue()).append("\n");
        content.setText(s.toString());
    }
}
