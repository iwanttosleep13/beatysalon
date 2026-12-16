package com.example.beatysalon.data;

import com.google.firebase.firestore.DocumentSnapshot;

/** Maps the existing Firestore document structure, including old records. */
final class FirestoreMapper {
    private FirestoreMapper() {}

    static String value(DocumentSnapshot doc, String field) {
        String value = doc.getString(field);
        return value == null ? "" : value;
    }

    static BookingRecord booking(DocumentSnapshot doc) {
        String service = value(doc, "service");
        String serviceId = value(doc, "serviceId");
        if (serviceId.isEmpty()) serviceId = ServiceRepository.defaultId(service);
        return new BookingRecord(doc.getId(), value(doc, "name"), serviceId, service,
                value(doc, "date"), value(doc, "time"), value(doc, "slotId"));
    }

    static TimeSlot slot(DocumentSnapshot doc) {
        return new TimeSlot(doc.getId(), value(doc, "date"), value(doc, "time"),
                !Boolean.FALSE.equals(doc.getBoolean("isBooked")));
    }

    static SalonService service(DocumentSnapshot doc) {
        return new SalonService(doc.getId(), value(doc, "name"), !Boolean.FALSE.equals(doc.getBoolean("active")));
    }
}
