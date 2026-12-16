package com.example.beatysalon.data;

/** A document in available_slots; occupied slots stay linked to their booking. */
public final class TimeSlot {
    public final String id, date, time;
    public final boolean booked;
    public TimeSlot(String id, String date, String time, boolean booked) {
        this.id = id; this.date = date; this.time = time; this.booked = booked;
    }
    @Override public String toString() { return date + " — " + time; }
}
