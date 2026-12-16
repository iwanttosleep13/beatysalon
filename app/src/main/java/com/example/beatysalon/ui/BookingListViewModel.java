package com.example.beatysalon.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.beatysalon.data.*;
import com.google.android.gms.tasks.Task;
import java.util.ArrayList;
import java.util.List;

/** Holds the master list across UI recreation and provides filtered results. */
public final class BookingListViewModel extends ViewModel {
    private final BookingRepository repository = new BookingRepository();
    private final SlotRepository slots = new SlotRepository();
    private final ServiceRepository catalog = new ServiceRepository();
    private final MutableLiveData<List<BookingRecord>> records = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    public LiveData<List<BookingRecord>> records() { return records; }
    public LiveData<Boolean> loading() { return loading; }
    public LiveData<String> error() { return error; }

    public void refresh() {
        loading.setValue(true); error.setValue(null);
        repository.list().addOnSuccessListener(value -> { records.setValue(value); loading.setValue(false); })
                .addOnFailureListener(e -> { error.setValue(e.getLocalizedMessage()); loading.setValue(false); });
    }
    public List<BookingRecord> filter(String text, String service, boolean descending) {
        List<BookingRecord> data = records.getValue();
        return BookingRules.filter(data == null ? new ArrayList<>() : data, text, service, descending);
    }
    public Task<List<TimeSlot>> freeSlots() { return slots.list(true); }
    public Task<List<SalonService>> services() { return catalog.list(); }
    public Task<Boolean> cancel(String id) { return repository.cancel(id); }
    public Task<Void> update(String id, String name, SalonService service, TimeSlot slot) {
        return repository.update(id, name, service, slot);
    }
}
