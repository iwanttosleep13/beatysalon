package com.example.beatysalon;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.ResolverStyle;
import java.util.Locale;

/** Pure validation and chronological ordering for salon records. */
public final class BookingsUtils {
    private static final DateTimeFormatter DATE = new DateTimeFormatterBuilder()
            .appendPattern("d.M.uuuu").toFormatter(Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter DATE_OUT = DateTimeFormatter.ofPattern("dd.MM.uuuu", Locale.ROOT);
    private static final DateTimeFormatter TIME_OUT = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT);

    private BookingsUtils() {}

    public static boolean isNameValid(String name) {
        return name != null && name.trim().matches("[\\p{L}][\\p{L} '\\-]{0,79}");
    }

    public static boolean isPhoneValid(String phone) {
        return phone != null && phone.trim().matches("\\+?[0-9]{7,15}");
    }

    public static String normalizeDate(String value) {
        if (value == null) return "";
        try {
            String date = value.trim();
            if (date.matches("\\d{1,2}\\.\\d{1,2}\\.\\d{2}")) {
                int i = date.lastIndexOf('.');
                date = date.substring(0, i + 1) + "20" + date.substring(i + 1);
            }
            return LocalDate.parse(date, DATE).format(DATE_OUT);
        } catch (RuntimeException invalid) { return ""; }
    }

    public static String normalizeTime(String value) {
        if (value == null || !value.trim().matches("\\d{1,2}:\\d{1,2}")) return "";
        try {
            String[] p = value.trim().split(":");
            return LocalTime.of(Integer.parseInt(p[0]), Integer.parseInt(p[1])).format(TIME_OUT);
        } catch (RuntimeException invalid) { return ""; }
    }

    public static boolean isDateValid(String date) { return !normalizeDate(date).isEmpty(); }
    public static boolean isTimeValid(String time) { return !normalizeTime(time).isEmpty(); }

    public static long chronologicalKey(String date, String time) {
        try {
            LocalDate d = LocalDate.parse(normalizeDate(date), DATE_OUT);
            LocalTime t = LocalTime.parse(normalizeTime(time), TIME_OUT);
            return d.toEpochDay() * 1440L + t.toSecondOfDay() / 60;
        } catch (RuntimeException invalid) { return Long.MAX_VALUE; }
    }

    public static boolean isBookingComplete(String name, String phone, String date,
                                            String time, String service) {
        return isNameValid(name) && isPhoneValid(phone) && isDateValid(date)
                && isTimeValid(time) && service != null && !service.trim().isEmpty();
    }
}
