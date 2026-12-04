package com.coursework.conferenceadmin.utils;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TimePicker;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Small helpers shared by several screens, so the same code is not repeated.
 */
public class FormUtils {

    /** Trimmed text of an EditText. */
    public static String getText(EditText input) {
        return input.getText().toString().trim();
    }

    /** Fills a Spinner with the items of a string-array resource. */
    public static void setUpSpinner(Context context, Spinner spinner, int arrayId) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                context, arrayId, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    /** Selects the row of the Spinner whose text equals value. */
    public static void selectSpinnerValue(Context context, Spinner spinner, int arrayId, String value) {
        String[] items = context.getResources().getStringArray(arrayId);
        for (int i = 0; i < items.length; i++) {
            if (items[i].equals(value)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    /**
     * Opens a DatePickerDialog and writes the chosen date into the EditText as dd/MM/yyyy.
     * The picker starts on the date already in the box, or on today.
     */
    public static void showDatePicker(Context context, final EditText dateInput) {
        Calendar calendar = Calendar.getInstance();
        String typed = getText(dateInput);
        if (ValidationUtils.isValidDate(typed)) {
            try {
                SimpleDateFormat format = new SimpleDateFormat(ValidationUtils.DATE_FORMAT, Locale.UK);
                calendar.setTime(format.parse(typed));
            } catch (ParseException e) {
                // keep today's date
            }
        }

        new DatePickerDialog(context, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int day) {
                // Calendar months start at 0, so add 1
                dateInput.setText(String.format(Locale.UK, "%02d/%02d/%04d", day, month + 1, year));
            }
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    /** Opens a 24-hour TimePickerDialog and writes the chosen time into the EditText as HH:mm. */
    public static void showTimePicker(Context context, final EditText timeInput) {
        int hour = 9;
        int minute = 0;
        String typed = getText(timeInput);
        if (ValidationUtils.isValidTime(typed)) {
            hour = Integer.parseInt(typed.substring(0, 2));
            minute = Integer.parseInt(typed.substring(3, 5));
        }

        new TimePickerDialog(context, new TimePickerDialog.OnTimeSetListener() {
            @Override
            public void onTimeSet(TimePicker view, int hourOfDay, int chosenMinute) {
                timeInput.setText(String.format(Locale.UK, "%02d:%02d", hourOfDay, chosenMinute));
            }
        }, hour, minute, true).show();
    }
}
