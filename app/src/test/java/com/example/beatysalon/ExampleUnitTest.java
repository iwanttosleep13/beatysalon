package com.example.beatysalon;

import org.junit.Test;

import static org.junit.Assert.*;

public class ExampleUnitTest {

    // 1. Корректное имя клиента
    @Test
    public void nameValid_returnsTrue() {
        assertTrue(BookingsUtils.isNameValid("Мария"));
    }

    // 2. Пустое имя клиента
    @Test
    public void nameEmpty_returnsFalse() {
        assertFalse(BookingsUtils.isNameValid(""));
    }

    // 3. Имя null
    @Test
    public void nameNull_returnsFalse() {
        assertFalse(BookingsUtils.isNameValid(null));
    }

    // 4. Корректный телефон из 11 цифр
    @Test
    public void phoneValid_returnsTrue() {
        assertTrue(BookingsUtils.isPhoneValid("89001234567"));
    }

    // 5. Телефон с пробелами, скобками и дефисами
    @Test
    public void phoneWithFormatting_returnsTrue() {
        assertTrue(BookingsUtils.isPhoneValid("+7 (900) 123-45-67"));
    }

    // 6. Слишком короткий телефон
    @Test
    public void phoneTooShort_returnsFalse() {
        assertFalse(BookingsUtils.isPhoneValid("12345"));
    }

    // 7. Приведение даты к формату дд.ММ.гггг
    @Test
    public void normalizeDate_addsLeadingZeros() {
        assertEquals("05.01.2026", BookingsUtils.normalizeDate("5.1.2026"));
    }

    // 8. Дата в правильном формате не меняется
    @Test
    public void normalizeDate_keepsCorrectDate() {
        assertEquals("15.11.2026", BookingsUtils.normalizeDate("15.11.2026"));
    }

    // 9. Приведение времени к формату чч:мм
    @Test
    public void normalizeTime_addsLeadingZeros() {
        assertEquals("09:05", BookingsUtils.normalizeTime("9:5"));
    }

    // 10. Время в правильном формате не меняется
    @Test
    public void normalizeTime_keepsCorrectTime() {
        assertEquals("14:00", BookingsUtils.normalizeTime("14:00"));
    }

    // 11. Корректная дата
    @Test
    public void dateValid_returnsTrue() {
        assertTrue(BookingsUtils.isDateValid("15.11.2026"));
    }

    // 12. Некорректная дата (31 месяц не бывает)
    @Test
    public void dateInvalid_returnsFalse() {
        assertFalse(BookingsUtils.isDateValid("32.13.2026"));
    }

    // 13. Некорректное время
    @Test
    public void timeInvalid_returnsFalse() {
        assertFalse(BookingsUtils.isTimeValid("25:00"));
    }

    // 14. Полная корректная запись
    @Test
    public void bookingComplete_returnsTrue() {
        assertTrue(BookingsUtils.isBookingComplete(
                "Мария", "89001234567", "15.11.2026", "14:00", "Маникюр"));
    }

    // 15. Запись без услуги считается неполной
    @Test
    public void bookingWithoutService_returnsFalse() {
        assertFalse(BookingsUtils.isBookingComplete(
                "Мария", "89001234567", "15.11.2026", "14:00", ""));
    }
}
