package com.fooddonation.util;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class DateTimeUtil {
    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(DATE_TIME_PATTERN);

    private DateTimeUtil() {
    }

    public static LocalDateTime parse(String value) throws AppException {
        try {
            return LocalDateTime.parse(value.trim(), FORMATTER);
        } catch (DateTimeParseException | NullPointerException ex) {
            throw new AppException("Use date/time format " + DATE_TIME_PATTERN + ".");
        }
    }

    public static String format(LocalDateTime value) {
        return value == null ? "" : value.format(FORMATTER);
    }

    public static Timestamp toTimestamp(LocalDateTime value) {
        return value == null ? null : Timestamp.valueOf(value);
    }

    public static LocalDateTime fromTimestamp(Timestamp value) {
        return value == null ? null : value.toLocalDateTime();
    }
}
