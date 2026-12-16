package com.example.beatysalon;
public class BookingsUtils {

    // Имя клиента не должно быть null или состоять из пробелов
    public static boolean isNameValid(String name) {
        return name != null && !name.trim().isEmpty();
    }

    // Телефон: после удаления всех не-цифр должно остаться 10 или 11 цифр
    public static boolean isPhoneValid(String phone) {
        if (phone == null) return false;
        String digits = phone.replaceAll("\\D", "");
        return digits.length() == 10 || digits.length() == 11;
    }

    // Дата приводится к формату дд.ММ.гггг (например, 5.1.2026 -> 05.01.2026)
    public static String normalizeDate(String date) {
        if (date == null) return "";
        String[] p = date.trim().split("\\.");
        if (p.length != 3) return date.trim();
        return pad(p[0]) + "." + pad(p[1]) + "." + p[2];
    }

    // Время приводится к формату чч:мм (например, 9:5 -> 09:05)
    public static String normalizeTime(String time) {
        if (time == null) return "";
        String[] p = time.trim().split(":");
        if (p.length != 2) return time.trim();
        return pad(p[0]) + ":" + pad(p[1]);
    }

    // Проверка корректности даты в формате дд.ММ.гггг
    public static boolean isDateValid(String date) {
        String d = normalizeDate(date);
        if (!d.matches("\\d{2}\\.\\d{2}\\.\\d{4}")) return false;
        int day = Integer.parseInt(d.substring(0, 2));
        int month = Integer.parseInt(d.substring(3, 5));
        return day >= 1 && day <= 31 && month >= 1 && month <= 12;
    }

    // Проверка корректности времени в формате чч:мм
    public static boolean isTimeValid(String time) {
        String t = normalizeTime(time);
        if (!t.matches("\\d{2}:\\d{2}")) return false;
        int h = Integer.parseInt(t.substring(0, 2));
        int m = Integer.parseInt(t.substring(3, 5));
        return h >= 0 && h <= 23 && m >= 0 && m <= 59;
    }

    // Запись считается полной, если все данные заполнены и корректны
    public static boolean isBookingComplete(String name, String phone, String date,
                                            String time, String service) {
        return isNameValid(name) && isPhoneValid(phone)
                && isDateValid(date) && isTimeValid(time)
                && service != null && !service.trim().isEmpty();
    }

    private static String pad(String s) {
        s = s.trim();
        return s.length() == 1 ? "0" + s : s;
    }
}