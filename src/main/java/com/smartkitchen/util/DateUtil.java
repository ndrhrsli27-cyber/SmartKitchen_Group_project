package com.smartkitchen.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Converts between screen dates (dd/MM/yyyy) and LocalDate. */
public final class DateUtil {
    private static final DateTimeFormatter SCREEN_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private DateUtil() {
    }

    /** @throws DateTimeParseException if the text is not a valid dd/MM/yyyy date */
    public static LocalDate parse(String text) {
        return LocalDate.parse(text, SCREEN_FORMAT);
    }

    public static String format(LocalDate date) {
        return date.format(SCREEN_FORMAT);
    }
}
