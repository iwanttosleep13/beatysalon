package com.example.beatysalon.data;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Maintains the service catalog. Retiring a service preserves old bookings. */
public final class ServiceRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    public static final String COLLECTION = "services";
    public static List<SalonService> defaults() {
        return Arrays.asList(new SalonService("manicure", "Маникюр", true),
                new SalonService("pedicure", "Педикюр", true));
    }

    public static String defaultId(String name) {
        for (SalonService s : defaults()) if (s.name.equals(name)) return s.id;
        return "";
    }

    public Task<List<SalonService>> list() {
        return db.collection(COLLECTION).get().continueWith(task -> {
            List<SalonService> list = new ArrayList<>();
            for (DocumentSnapshot d : task.getResult().getDocuments()) {
                SalonService s = FirestoreMapper.service(d);
                if (!s.name.isEmpty()) list.add(s);
            }
            list.sort((a,b) -> a.name.compareToIgnoreCase(b.name));
            return list;
        });
    }

    public Task<Void> initializeDefaults() {
        return db.runTransaction(tx -> {
            List<SalonService> defaults = defaults();
            List<DocumentReference> refs = new ArrayList<>();
            List<Boolean> exists = new ArrayList<>();
            for (SalonService s : defaults) {
                DocumentReference ref = db.collection(COLLECTION).document(s.id);
                refs.add(ref); exists.add(tx.get(ref).exists());
            }
            for (int i=0; i<defaults.size(); i++) {
                if (!exists.get(i)) tx.set(refs.get(i), data(defaults.get(i).name, true));
            }
            return null;
        });
    }

    public Task<DocumentReference> add(String name) {
        return db.collection(COLLECTION).add(data(name, true));
    }

    public Task<Void> update(String id, String name, boolean active) {
        return db.collection(COLLECTION).document(id).update(data(name, active));
    }

    // Soft deletion keeps the logical reference and historical service name intact.
    public Task<Void> retire(String id) {
        return db.collection(COLLECTION).document(id).update("active", false);
    }

    private static Map<String,Object> data(String name, boolean active) {
        Map<String,Object> data = new HashMap<>();
        data.put("name", name.trim()); data.put("active", active);
        return data;
    }
}
