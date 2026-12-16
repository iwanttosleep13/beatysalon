package com.example.beatysalon.ui;

import androidx.lifecycle.ViewModel;
import com.example.beatysalon.data.*;
import com.google.android.gms.tasks.Task;
import java.util.List;
import java.util.Map;

public final class StatisticsViewModel extends ViewModel {
    private final BookingRepository bookings = new BookingRepository();
    private final SlotRepository slots = new SlotRepository();
    public Task<List<BookingRecord>> bookings() { return bookings.list(); }
    public Task<List<TimeSlot>> slots() { return slots.list(false); }
    public Map<String,Integer> byService(List<BookingRecord> records) { return BookingRules.countByService(records); }
}
