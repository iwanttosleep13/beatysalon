package com.example.beatysalon.ui;

import androidx.lifecycle.ViewModel;
import com.example.beatysalon.data.*;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import java.util.List;

/** Operations available in the master cabinet. */
public final class AdminViewModel extends ViewModel {
    private final SlotRepository slots = new SlotRepository();
    private final ServiceRepository catalog = new ServiceRepository();
    public Task<List<TimeSlot>> freeSlots() { return slots.list(true); }
    public Task<Void> addSlot(String date, String time) { return slots.add(date, time); }
    public Task<Void> editSlot(String id, String date, String time) { return slots.move(id, date, time); }
    public Task<Boolean> deleteSlot(String id) { return slots.deleteFree(id); }
    public Task<Void> seed() { return catalog.initializeDefaults(); }
    public Task<List<SalonService>> services() { return catalog.list(); }
    public Task<DocumentReference> addService(String name) { return catalog.add(name); }
    public Task<Void> updateService(String id, String name, boolean active) { return catalog.update(id, name, active); }
    public Task<Void> retireService(String id) { return catalog.retire(id); }
}
