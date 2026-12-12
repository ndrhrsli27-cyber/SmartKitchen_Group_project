package com.smartkitchen.util;

/** Small helpers for showing numbers on screen. */
public final class FormatUtil {

    private FormatUtil() {
    }

    /** 2 becomes "2", 1.5 stays "1.5". */
    public static String quantity(double value) {
        if (value == Math.rint(value)) {
            return String.valueOf((long) value);
        }
        return String.format("%.2f", value);
    }

    public static String money(double value) {
        return String.format("RM %.2f", value);
    }
}
