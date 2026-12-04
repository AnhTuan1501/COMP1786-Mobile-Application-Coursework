package com.coursework.conferenceadmin.utils;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ValidationUtilsTest {

    @Test
    public void dates() {
        assertTrue(ValidationUtils.isValidDate("25/12/2026"));
        assertTrue(ValidationUtils.isValidDate("29/02/2028"));
        assertFalse(ValidationUtils.isValidDate("31/02/2026"));
        assertFalse(ValidationUtils.isValidDate("1/1/2026"));
        assertFalse(ValidationUtils.isValidDate("2026-12-25"));
        assertFalse(ValidationUtils.isValidDate(""));
        assertFalse(ValidationUtils.isValidDate(null));
    }

    @Test
    public void times() {
        assertTrue(ValidationUtils.isValidTime("09:30"));
        assertTrue(ValidationUtils.isValidTime("23:59"));
        assertFalse(ValidationUtils.isValidTime("24:00"));
        assertFalse(ValidationUtils.isValidTime("9:30"));
        assertFalse(ValidationUtils.isValidTime("12:60"));
    }

    @Test
    public void emails() {
        assertTrue(ValidationUtils.isValidEmail("name@example.com"));
        assertTrue(ValidationUtils.isValidEmail("first.last+tag@uni.ac.uk"));
        assertFalse(ValidationUtils.isValidEmail("name@example"));
        assertFalse(ValidationUtils.isValidEmail("name example.com"));
        assertFalse(ValidationUtils.isValidEmail("@example.com"));
        assertFalse(ValidationUtils.isValidEmail("name@@example.com"));
    }

    @Test
    public void phones() {
        assertTrue(ValidationUtils.isValidPhone("+44 20 7946 0958"));
        assertTrue(ValidationUtils.isValidPhone("0912345678"));
        assertFalse(ValidationUtils.isValidPhone("1234567"));          // too short
        assertFalse(ValidationUtils.isValidPhone("1234567890123456")); // too long
        assertFalse(ValidationUtils.isValidPhone("09-1234-5678"));     // dashes not allowed
        assertFalse(ValidationUtils.isValidPhone("phone123"));
        assertFalse(ValidationUtils.isValidPhone("12+3456789"));       // + only at the start
    }
}
