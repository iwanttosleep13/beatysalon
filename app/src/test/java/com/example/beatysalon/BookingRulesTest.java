package com.example.beatysalon;

import com.example.beatysalon.data.*;
import org.junit.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

/** Unit tests of rules that do not require an Android device or Firestore. */
public class BookingRulesTest {
    @Test public void calendarValidationRejectsImpossibleDates() {
        assertFalse(BookingsUtils.isDateValid("31.02.2026"));
        assertTrue(BookingsUtils.isDateValid("29.02.2028"));
        assertEquals("05.01.2026",BookingsUtils.normalizeDate("5.1.26"));
        assertEquals("09:05",BookingsUtils.normalizeTime("9:5"));
        assertFalse(BookingsUtils.isTimeValid("24:00"));
    }
    @Test public void validatesClientFields() {
        assertTrue(BookingsUtils.isNameValid("Анна-Мария"));
        assertFalse(BookingsUtils.isNameValid("Анна123"));
        assertTrue(BookingsUtils.isPhoneValid("+79991234567"));
        assertFalse(BookingsUtils.isPhoneValid("abc123"));
    }
    @Test public void sortsAcrossMonthsAndYears() {
        TimeSlot later=new TimeSlot("2","01.01.2027","09:00",false);
        TimeSlot earlier=new TimeSlot("1","30.12.2026","18:00",false);
        assertEquals(earlier,BookingRules.sortSlots(Arrays.asList(later,earlier)).get(0));
    }
    @Test public void filtersAndCountsBookings() {
        BookingRecord a=new BookingRecord("a","Мария","manicure","Маникюр","30.12.2026","10:00","s1");
        BookingRecord b=new BookingRecord("b","Анна","pedicure","Педикюр","01.01.2027","09:00","s2");
        List<BookingRecord> input=Arrays.asList(b,a);
        assertEquals(a,BookingRules.filter(input,"мария","",false).get(0));
        assertEquals(b,BookingRules.filter(input,"","Педикюр",true).get(0));
        assertEquals(a,BookingRules.filter(input,"","",false).get(0));
        assertEquals(Integer.valueOf(1),BookingRules.countByService(input).get("Маникюр"));
    }
}
