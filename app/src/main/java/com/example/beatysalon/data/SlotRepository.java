package com.example.beatysalon.data;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Reads and edits free slots; checks occupancy inside every destructive transaction. */
public final class SlotRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private static final String COLLECTION = "available_slots";

    public Task<List<TimeSlot>> list(boolean freeOnly) {
        Task<com.google.firebase.firestore.QuerySnapshot> query = freeOnly
                ? db.collection(COLLECTION).whereEqualTo("isBooked", false).get()
                : db.collection(COLLECTION).get();
        return query.continueWith(task -> {
            List<TimeSlot> slots = new ArrayList<>();
            for (DocumentSnapshot doc : task.getResult().getDocuments()) {
                TimeSlot slot = FirestoreMapper.slot(doc);
                if (!slot.date.isEmpty() && !slot.time.isEmpty()) slots.add(slot);
            }
            return BookingRules.sortSlots(slots);
        });
    }

    public Task<Void> add(String date, String time) { return save(null, date, time); }

    public Task<Void> move(String id, String date, String time) { return save(id, date, time); }

    private Task<Void> save(String previous, String date, String time) {
        return db.collection(COLLECTION).whereEqualTo("date", date).whereEqualTo("time", time)
                .get().continueWithTask(query -> {
                    for (DocumentSnapshot existing : query.getResult().getDocuments()) {
                        if (!existing.getId().equals(previous)) return Tasks.forException(conflict("Это время уже существует"));
                    }
                    String newId = previous != null ? previous : date.replace(".", "-") + "_" + time.replace(":", "-");
                    DocumentReference ref = db.collection(COLLECTION).document(newId);
                    // New deterministic IDs prevent two simultaneous additions of the same time.
                    DocumentReference uniqueRef = db.collection(COLLECTION)
                            .document(date.replace(".", "-") + "_" + time.replace(":", "-"));
                    return db.runTransaction(tx -> {
                        DocumentSnapshot old = tx.get(ref);
                        DocumentSnapshot unique = newId.equals(uniqueRef.getId()) ? old : tx.get(uniqueRef);
                        if (previous == null && old.exists()) throw conflict("Это время уже существует");
                        if (previous != null && (!old.exists() || !Boolean.FALSE.equals(old.getBoolean("isBooked"))))
                            throw conflict("Это время уже занято или удалено");
                        if (!newId.equals(uniqueRef.getId()) && unique.exists())
                            throw conflict("Это время уже существует");
                        Map<String,Object> values = new HashMap<>();
                        values.put("date", date); values.put("time", time); values.put("isBooked", false);
                        // Move free slots to the deterministic ID; a booked slot cannot be moved.
                        if (!newId.equals(uniqueRef.getId())) tx.delete(ref);
                        tx.set(uniqueRef, values);
                        return null;
                    });
                });
    }

    public Task<Boolean> deleteFree(String id) {
        DocumentReference ref = db.collection(COLLECTION).document(id);
        return db.runTransaction(tx -> {
            DocumentSnapshot old = tx.get(ref);
            if (!old.exists() || !Boolean.FALSE.equals(old.getBoolean("isBooked"))) return false;
            tx.delete(ref);
            return true;
        });
    }

    private static FirebaseFirestoreException conflict(String message) {
        return new FirebaseFirestoreException(message, FirebaseFirestoreException.Code.ABORTED);
    }
}
