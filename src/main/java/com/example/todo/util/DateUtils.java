package com.example.todo.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/** Simple date parsing/formatting helpers (Java 7). */
public final class DateUtils {
    private static final String DEFAULT_PATTERN = "yyyy-MM-dd HH:mm";

    private DateUtils() {}

    public static Date parse(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        SimpleDateFormat sdf = new SimpleDateFormat(DEFAULT_PATTERN);
        try {
            return sdf.parse(text);
        } catch (ParseException e) {
            throw new IllegalArgumentException("Invalid date: " + text + " expecting pattern " + DEFAULT_PATTERN);
        }
    }

    public static String format(Date date) {
        if (date == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat(DEFAULT_PATTERN);
        return sdf.format(date);
    }
}

