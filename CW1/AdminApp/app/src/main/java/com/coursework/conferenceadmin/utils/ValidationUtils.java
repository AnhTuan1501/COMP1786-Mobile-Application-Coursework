package com.coursework.conferenceadmin.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;

/**
 * Input checks used by the event and session forms.
 * Plain Java only, so they can be tested with JUnit.
 */
public class ValidationUtils {

    public static final String DATE_FORMAT = "dd/MM/yyyy";

    /** A real calendar date written as dd/MM/yyyy, e.g. 25/12/2026. */
    public static boolean isValidDate(String text) {
        if (text == null) {
            return false;
        }
        text = text.trim();
        if (!text.matches("\\d{2}/\\d{2}/\\d{4}")) {
            return false;
        }
        SimpleDateFormat format = new SimpleDateFormat(DATE_FORMAT, Locale.UK);
        // Not lenient, so 31/02/2026 or 10/13/2026 are rejected
        format.setLenient(false);
        try {
            format.parse(text);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    /** A time written as HH:mm in 24-hour format, e.g. 09:30. */
    public static boolean isValidTime(String text) {
        if (text == null) {
            return false;
        }
        return text.trim().matches("([01]\\d|2[0-3]):[0-5]\\d");
    }

    /**
     * A simple email check: something@domain.ending, no spaces.
     * (A plain regular expression is used instead of android.util.Patterns
     * so that this method can be unit tested without Android.)
     */
    public static boolean isValidEmail(String text) {
        if (text == null) {
            return false;
        }
        return text.trim().matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    }

    /** 8 to 15 digits; spaces and one leading + are allowed, e.g. +44 20 7946 0958. */
    public static boolean isValidPhone(String text) {
        if (text == null) {
            return false;
        }
        String phone = text.trim();
        if (!phone.matches("\\+?[0-9 ]+")) {
            return false;
        }
        int digits = phone.replace("+", "").replace(" ", "").length();
        return digits >= 8 && digits <= 15;
    }
}
