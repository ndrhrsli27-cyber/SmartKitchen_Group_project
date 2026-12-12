package com.smartkitchen.util;

import com.smartkitchen.model.Urgency;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Calculation module: days left and urgency level. */
public final class ExpiryCalculator {

    private ExpiryCalculator() {
    }

    /** Days from today until the expiry date. Negative means already expired. */
    public static long daysLeft(LocalDate expiryDate) {
        return daysLeft(LocalDate.now(), expiryDate);
    }

    public static long daysLeft(LocalDate today, LocalDate expiryDate) {
        return ChronoUnit.DAYS.between(today, expiryDate);
    }

    public static Urgency urgencyOf(long daysLeft) {
        if (daysLeft < 0) {
            return Urgency.EXPIRED;
        }
        if (daysLeft <= 3) {
            return Urgency.WITHIN_3_DAYS;
        }
        if (daysLeft <= 7) {
            return Urgency.WITHIN_7_DAYS;
        }
        return Urgency.FRESH;
    }

    /** Short text for screens, for example "expired 1 day ago", "today", "5 days". */
    public static String describe(long daysLeft) {
        if (daysLeft < 0) {
            long ago = -daysLeft;
            return "expired " + ago + (ago == 1 ? " day" : " days") + " ago";
        }
        if (daysLeft == 0) {
            return "today";
        }
        return daysLeft + (daysLeft == 1 ? " day" : " days");
    }
}
