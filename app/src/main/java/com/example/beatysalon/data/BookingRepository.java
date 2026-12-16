package com.example.beatysalon.data;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** All booking reads and transactional writes. Firestore tasks are asynchronous. */
public final class BookingRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public Task<List<BookingRecord>> list() {
        return db.collection("bookings").get().continueWith(task -> {
            List<BookingRecord> list = new ArrayList<>();
            for (DocumentSnapshot doc : task.getResult().getDocuments()) list.add(FirestoreMapper.booking(doc));
            return list;
        });
    }

    public Task<BookingRecord> get(String id) {
        return db.collection("bookings").document(id).get().continueWith(task -> {
            DocumentSnapshot doc = task.getResult();
            return doc.exists() ? FirestoreMapper.booking(doc) : null;
        });
    }

    public Task<BookingRecord> create(String name, SalonService service, TimeSlot selected) {
        DocumentReference bookingRef = db.collection("bookings").document();
        DocumentReference slotRef = db.collection("available_slots").document(selected.id);
        return db.runTransaction(tx -> {
            DocumentSnapshot slot = tx.get(slotRef);
            TimeSlot actual = requireFree(slot);
            DocumentSnapshot serviceDoc = tx.get(db.collection(ServiceRepository.COLLECTION).document(service.id));
            SalonService current = serviceDoc.exists() ? FirestoreMapper.service(serviceDoc) : service;
            if (!current.active || (!serviceDoc.exists() && !service.id.equals(ServiceRepository.defaultId(service.name))))
                throw conflict("Услуга больше недоступна");
            tx.update(slotRef, "isBooked", true);
            tx.set(bookingRef, data(name, current, actual));
            return new BookingRecord(bookingRef.getId(), name, current.id, current.name,
                    actual.date, actual.time, actual.id);
        });
    }

    public Task<Boolean> cancel(String id) {
        DocumentReference bookingRef = db.collection("bookings").document(id);
        return db.runTransaction(tx -> {
            DocumentSnapshot booking = tx.get(bookingRef);
            if (!booking.exists()) return false;
            String slotId = FirestoreMapper.value(booking, "slotId");
            DocumentReference slotRef = slotId.isEmpty() ? null : db.collection("available_slots").document(slotId);
            DocumentSnapshot slot = slotRef == null ? null : tx.get(slotRef);
            if (slot != null && slot.exists()) tx.update(slotRef, "isBooked", false);
            tx.delete(bookingRef);
            return true;
        });
    }

    /** Changes the booking and, when necessary, reserves the new slot and frees the old one atomically. */
    public Task<Void> update(String id, String name, SalonService service, TimeSlot selected) {
        DocumentReference bookingRef = db.collection("bookings").document(id);
        return db.runTransaction(tx -> {
            DocumentSnapshot booking = tx.get(bookingRef);
            if (!booking.exists()) throw conflict("Запись уже удалена");
            BookingRecord previous = FirestoreMapper.booking(booking);
            boolean moving = selected != null && !selected.id.equals(previous.slotId);
            TimeSlot actual = new TimeSlot(previous.slotId, previous.date, previous.time, true);
            DocumentReference next = null, old = null;
            DocumentSnapshot oldSnapshot = null;
            if (moving) {
                next = db.collection("available_slots").document(selected.id);
                actual = requireFree(tx.get(next));
                if (!previous.slotId.isEmpty()) {
                    old = db.collection("available_slots").document(previous.slotId);
                    oldSnapshot = tx.get(old);
                }
                // All reads precede writes in a Firestore transaction.
                tx.update(next, "isBooked", true);
                if (oldSnapshot != null && oldSnapshot.exists()) tx.update(old, "isBooked", false);
            }
            tx.update(bookingRef, data(name, service, actual));
            return null;
        });
    }

    private static TimeSlot requireFree(DocumentSnapshot snap) throws FirebaseFirestoreException {
        if (!snap.exists() || !Boolean.FALSE.equals(snap.getBoolean("isBooked"))) {
            throw conflict("Это время уже занято или удалено");
        }
        return FirestoreMapper.slot(snap);
    }

    private static FirebaseFirestoreException conflict(String message) {
        return new FirebaseFirestoreException(message, FirebaseFirestoreException.Code.ABORTED);
    }

    private static Map<String, Object> data(String name, SalonService service, TimeSlot slot) {
        Map<String,Object> data = new HashMap<>();
        data.put("name", name); data.put("service", service.name); data.put("serviceId", service.id);
        data.put("date", slot.date); data.put("time", slot.time); data.put("slotId", slot.id);
        return data;
    }
}
