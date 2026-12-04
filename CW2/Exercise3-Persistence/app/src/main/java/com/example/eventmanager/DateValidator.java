package com.example.eventmanager;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;

/**
 * Checks that a date typed by the user is a real date in the format dd/MM/yyyy.
 */
public class DateValidator {

    public static final String DATE_FORMAT = "dd/MM/yyyy";

    public static boolean isValidDate(String text) {
        if (text == null) {
            return false;
        }
        text = text.trim();

        // Must look like 2 digits / 2 digits / 4 digits, e.g. 25/12/2026
        if (!text.matches("\\d{2}/\\d{2}/\\d{4}")) {
            return false;
        }

        SimpleDateFormat format = new SimpleDateFormat(DATE_FORMAT, Locale.UK);
        // Not lenient, so dates like 31/02/2026 or 10/13/2026 are rejected
        format.setLenient(false);
        try {
            format.parse(text);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }
}
