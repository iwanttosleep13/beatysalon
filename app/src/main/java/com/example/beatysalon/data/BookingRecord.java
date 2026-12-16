package com.example.beatysalon.data;

/** Immutable booking document, including its logical foreign keys. */
public final class BookingRecord {
    public final String id, name, serviceId, service, date, time, slotId;
    public BookingRecord(String id, String name, String serviceId, String service,
                         String date, String time, String slotId) {
        this.id = id; this.name = name; this.serviceId = serviceId; this.service = service;
        this.date = date; this.time = time; this.slotId = slotId;
    }
}
