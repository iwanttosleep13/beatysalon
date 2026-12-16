package com.example.beatysalon.data;

import com.example.beatysalon.BookingsUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/** Filter, sort and aggregate without Android or database dependencies. */
public final class BookingRules {
    private BookingRules() {}

    public static List<BookingRecord> filter(List<BookingRecord> bookings, String query,
                                             String service, boolean newestFirst) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<BookingRecord> result = new ArrayList<>();
        for (BookingRecord b : bookings) {
            String haystack = (b.name + " " + b.service + " " + b.date + " " + b.time)
                    .toLowerCase(Locale.ROOT);
            if (haystack.contains(q) && (service == null || service.isEmpty()
                    || service.equals(b.service))) result.add(b);
        }
        Comparator<BookingRecord> date = Comparator.comparingLong(
                b -> BookingsUtils.chronologicalKey(b.date, b.time));
        result.sort(newestFirst ? date.reversed() : date);
        return result;
    }

    public static Map<String, Integer> countByService(List<BookingRecord> bookings) {
        Map<String, Integer> counts = new TreeMap<>();
        for (BookingRecord b : bookings) {
            counts.merge(b.service == null || b.service.isEmpty() ? "—" : b.service, 1, Integer::sum);
        }
        return counts;
    }

    public static List<TimeSlot> sortSlots(List<TimeSlot> slots) {
        List<TimeSlot> copy = new ArrayList<>(slots);
        copy.sort(Comparator.comparingLong(s -> BookingsUtils.chronologicalKey(s.date, s.time)));
        return copy;
    }
}
