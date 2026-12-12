package com.smartkitchen.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.smartkitchen.model.Urgency;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class CalculatorTest {

    @Test
    void daysLeftCountsDaysBetweenTodayAndExpiry() {
        LocalDate today = LocalDate.of(2026, 12, 12);
        assertEquals(2, ExpiryCalculator.daysLeft(today, LocalDate.of(2026, 12, 14)));
        assertEquals(-1, ExpiryCalculator.daysLeft(today, LocalDate.of(2026, 12, 11)));
        assertEquals(0, ExpiryCalculator.daysLeft(today, today));
    }

    @Test
    void urgencyLevelsMatchTheProposal() {
        assertEquals(Urgency.EXPIRED, ExpiryCalculator.urgencyOf(-1));
        assertEquals(Urgency.WITHIN_3_DAYS, ExpiryCalculator.urgencyOf(0));
        assertEquals(Urgency.WITHIN_3_DAYS, ExpiryCalculator.urgencyOf(3));
        assertEquals(Urgency.WITHIN_7_DAYS, ExpiryCalculator.urgencyOf(4));
        assertEquals(Urgency.WITHIN_7_DAYS, ExpiryCalculator.urgencyOf(7));
        assertEquals(Urgency.FRESH, ExpiryCalculator.urgencyOf(8));
    }

    @Test
    void describeWritesReadableText() {
        assertEquals("expired 1 day ago", ExpiryCalculator.describe(-1));
        assertEquals("today", ExpiryCalculator.describe(0));
        assertEquals("1 day", ExpiryCalculator.describe(1));
        assertEquals("5 days", ExpiryCalculator.describe(5));
    }

    @Test
    void wasteCostIsQuantityTimesUnitPrice() {
        assertEquals(6.50, CostCalculator.wasteCost(1, 6.50), 0.0001);
        assertEquals(18.00, CostCalculator.wasteCost(3, 6.00), 0.0001);
    }

    @Test
    void quantityToBuyIsMinimumMinusCurrentAndNeverNegative() {
        assertEquals(2, CostCalculator.quantityToBuy(2, 0), 0.0001);
        assertEquals(2, CostCalculator.quantityToBuy(3, 1), 0.0001);
        assertEquals(0, CostCalculator.quantityToBuy(1, 5), 0.0001);
    }
}
