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
        refresh.setEnabled(false);content.setText(getString(R.string.ui_6ee931f5bb));
        model.bookings().addOnSuccessListener(this,records->model.slots()
                .addOnSuccessListener(this,slots->{show(records,slots);refresh.setEnabled(true);})
                .addOnFailureListener(this,e->error()))
                .addOnFailureListener(this,e->error());
    }
    private void error(){content.setText(getString(R.string.ui_5b6ddaa618));refresh.setEnabled(true);}
    private void show(List<BookingRecord> records,List<TimeSlot> slots){
        long booked=0;for(TimeSlot slot:slots)if(slot.booked)booked++;
        double occupancy=slots.isEmpty()?0:100.0*booked/slots.size();
        StringBuilder s=new StringBuilder(getString(R.string.ui_27c35b4e0b)).append(records.size())
                .append(getString(R.string.ui_d83d6e4503)).append(slots.size()).append(getString(R.string.ui_73c8b053a4)).append(slots.size()-booked)
                .append(getString(R.string.ui_b7a7e927bd)).append(booked).append(getString(R.string.ui_26e4776e74))
                .append(String.format(Locale.getDefault(),"%.1f%%",occupancy)).append(getString(R.string.ui_54501f987e));
        Map<String,Integer> groups=model.byService(records);
        if(groups.isEmpty())s.append(getString(R.string.ui_ef07a4f4c3));
        for(Map.Entry<String,Integer> item:groups.entrySet())s.append(item.getKey()).append(": ").append(item.getValue()).append("\n");
        content.setText(s.toString());
    }
}
