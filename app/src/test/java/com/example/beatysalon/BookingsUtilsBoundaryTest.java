package com.example.beatysalon;

import org.junit.Test;
import static org.junit.Assert.*;

/** Requirements-based checks. Failures are preserved as defect evidence. */
public class BookingsUtilsBoundaryTest {
    @Test public void impossibleCalendarDateRejected() {
        assertFalse("31 February does not exist", BookingsUtils.isDateValid("31.02.2026"));
    }
    @Test public void digitsInNameRejected() {
        assertFalse("Names must consist of letters, blanks or hyphens", BookingsUtils.isNameValid("123"));
    }
    @Test public void phoneWithLettersRejected() {
        assertFalse("A phone number must not contain letters", BookingsUtils.isPhoneValid("abc89001234567"));
    }
    @Test public void midnightAccepted() { assertTrue(BookingsUtils.isTimeValid("00:00")); }
    @Test public void lastMinuteAccepted() { assertTrue(BookingsUtils.isTimeValid("23:59")); }
    @Test public void minute60Rejected() { assertFalse(BookingsUtils.isTimeValid("12:60")); }
}
