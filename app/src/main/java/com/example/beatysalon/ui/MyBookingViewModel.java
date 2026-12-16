package com.example.beatysalon.ui;

import androidx.lifecycle.ViewModel;
import com.example.beatysalon.data.BookingRecord;
import com.example.beatysalon.data.BookingRepository;
import com.google.android.gms.tasks.Task;

/** Read/cancel the stored booking ID, including changes made by the master. */
public final class MyBookingViewModel extends ViewModel {
    private final BookingRepository repository = new BookingRepository();
    public Task<BookingRecord> load(String id) { return repository.get(id); }
    public Task<Boolean> cancel(String id) { return repository.cancel(id); }
}
