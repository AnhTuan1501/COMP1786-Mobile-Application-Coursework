package com.example.eventmanager;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DateValidatorTest {

    @Test
    public void acceptsRealDates() {
        assertTrue(DateValidator.isValidDate("25/12/2026"));
        assertTrue(DateValidator.isValidDate("29/02/2028")); // leap year
        assertTrue(DateValidator.isValidDate(" 01/01/2027 "));
    }

    @Test
    public void rejectsImpossibleDates() {
        assertFalse(DateValidator.isValidDate("31/02/2026"));
        assertFalse(DateValidator.isValidDate("29/02/2027")); // not a leap year
        assertFalse(DateValidator.isValidDate("10/13/2026"));
        assertFalse(DateValidator.isValidDate("00/05/2026"));
    }

    @Test
    public void rejectsWrongFormat() {
        assertFalse(DateValidator.isValidDate(""));
        assertFalse(DateValidator.isValidDate(null));
        assertFalse(DateValidator.isValidDate("1/1/2026"));
        assertFalse(DateValidator.isValidDate("2026-12-25"));
        assertFalse(DateValidator.isValidDate("25/12/2026abc"));
        assertFalse(DateValidator.isValidDate("tomorrow"));
    }
}
