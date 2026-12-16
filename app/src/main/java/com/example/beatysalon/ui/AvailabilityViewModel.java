package com.example.beatysalon.ui;

import androidx.lifecycle.ViewModel;
import com.example.beatysalon.data.SlotRepository;
import com.example.beatysalon.data.TimeSlot;
import com.google.android.gms.tasks.Task;
import java.util.List;

/** Queries the chronological list of available time slots. */
public final class AvailabilityViewModel extends ViewModel {
    private final SlotRepository repository = new SlotRepository();
    public Task<List<TimeSlot>> load() { return repository.list(true); }
}
