package com.example.beatysalon.data;

/** An entry in the services catalog. */
public final class SalonService {
    public final String id, name;
    public final boolean active;
    public SalonService(String id, String name, boolean active) {
        this.id = id; this.name = name; this.active = active;
    }
    @Override public String toString() { return name; }
}
