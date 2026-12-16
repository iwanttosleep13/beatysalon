package com.example.beatysalon.ui;

import androidx.lifecycle.ViewModel;
import com.example.beatysalon.BookingsUtils;
import com.example.beatysalon.data.*;
import com.google.android.gms.tasks.Task;
import java.util.List;

/** Business operations used by the client booking form. */
public final class BookingViewModel extends ViewModel {
    private final BookingRepository bookings = new BookingRepository();
    private final SlotRepository slots = new SlotRepository();
    private Task<BookingRecord> pending;
    public Task<List<TimeSlot>> freeSlots() { return slots.list(true); }
    public Task<BookingRecord> book(String name, SalonService service, TimeSlot slot) {
        if (pending == null) pending = bookings.create(name, service, slot);
        return pending;
    }
    public Task<BookingRecord> pending() { return pending; }
    public void clearPending() { pending = null; }
    public boolean validName(String name) { return BookingsUtils.isNameValid(name); }
}
