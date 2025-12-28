package com.syos.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DateTimeUtils utility class.
 * Tests all date/time formatting, parsing, and calculation methods.
 */
@DisplayName("DateTimeUtils Tests")
class DateTimeUtilsTest {
    
    @Test
    @DisplayName("Should not allow instantiation")
    void testCannotInstantiate() throws Exception {
        Constructor<DateTimeUtils> constructor = DateTimeUtils.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        try {
            constructor.newInstance();
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (InvocationTargetException e) {
            assertTrue(e.getCause() instanceof UnsupportedOperationException,
                    "Expected UnsupportedOperationException but got " + e.getCause().getClass());
            assertEquals("Utility class cannot be instantiated", e.getCause().getMessage());
        }
    }
    
    // formatDate tests
    
    @Test
    @DisplayName("Should format LocalDate correctly")
    void testFormatDate() {
        LocalDate date = LocalDate.of(2024, 1, 15);
        String formatted = DateTimeUtils.formatDate(date);
        assertEquals("2024-01-15", formatted);
    }
    
    @Test
    @DisplayName("Should return empty string for null date in formatDate")
    void testFormatDate_Null() {
        assertEquals("", DateTimeUtils.formatDate(null));
    }
    
    // formatDateTime tests
    
    @Test
    @DisplayName("Should format LocalDateTime correctly")
    void testFormatDateTime() {
        LocalDateTime dateTime = LocalDateTime.of(2024, 1, 15, 14, 30, 45);
        String formatted = DateTimeUtils.formatDateTime(dateTime);
        assertEquals("2024-01-15 14:30:45", formatted);
    }
    
    @Test
    @DisplayName("Should return empty string for null datetime in formatDateTime")
    void testFormatDateTime_Null() {
        assertEquals("", DateTimeUtils.formatDateTime(null));
    }
    
    // formatDateForDisplay tests
    
    @Test
    @DisplayName("Should format date for display correctly")
    void testFormatDateForDisplay() {
        LocalDate date = LocalDate.of(2024, 1, 15);
        String formatted = DateTimeUtils.formatDateForDisplay(date);
        assertEquals("15 Jan 2024", formatted);
    }
    
    @Test
    @DisplayName("Should handle different months in formatDateForDisplay")
    void testFormatDateForDisplay_DifferentMonths() {
        assertEquals("01 Dec 2024", DateTimeUtils.formatDateForDisplay(LocalDate.of(2024, 12, 1)));
        assertEquals("25 Mar 2024", DateTimeUtils.formatDateForDisplay(LocalDate.of(2024, 3, 25)));
    }
    
    @Test
    @DisplayName("Should return empty string for null date in formatDateForDisplay")
    void testFormatDateForDisplay_Null() {
        assertEquals("", DateTimeUtils.formatDateForDisplay(null));
    }
    
    // formatDateTimeForDisplay tests
    
    @Test
    @DisplayName("Should format datetime for display correctly")
    void testFormatDateTimeForDisplay() {
        LocalDateTime dateTime = LocalDateTime.of(2024, 1, 15, 14, 30);
        String formatted = DateTimeUtils.formatDateTimeForDisplay(dateTime);
        assertEquals("15 Jan 2024 14:30", formatted);
    }
    
    @Test
    @DisplayName("Should return empty string for null datetime in formatDateTimeForDisplay")
    void testFormatDateTimeForDisplay_Null() {
        assertEquals("", DateTimeUtils.formatDateTimeForDisplay(null));
    }
    
    // parseDate tests
    
    @Test
    @DisplayName("Should parse valid date string")
    void testParseDate_Valid() {
        LocalDate parsed = DateTimeUtils.parseDate("2024-01-15");
        assertEquals(LocalDate.of(2024, 1, 15), parsed);
    }
    
    @Test
    @DisplayName("Should throw exception for null date string")
    void testParseDate_Null() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> DateTimeUtils.parseDate(null)
        );
        assertTrue(ex.getMessage().contains("cannot be null or empty"));
    }
    
    @Test
    @DisplayName("Should throw exception for empty date string")
    void testParseDate_Empty() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> DateTimeUtils.parseDate("")
        );
        assertTrue(ex.getMessage().contains("cannot be null or empty"));
    }
    
    @Test
    @DisplayName("Should throw exception for whitespace date string")
    void testParseDate_Whitespace() {
        assertThrows(
            IllegalArgumentException.class,
            () -> DateTimeUtils.parseDate("   ")
        );
    }
    
    @Test
    @DisplayName("Should throw DateTimeParseException for invalid date format")
    void testParseDate_InvalidFormat() {
        assertThrows(
            DateTimeParseException.class,
            () -> DateTimeUtils.parseDate("15-01-2024")
        );
    }
    
    // parseDateTime tests
    
    @Test
    @DisplayName("Should parse valid datetime string")
    void testParseDateTime_Valid() {
        LocalDateTime parsed = DateTimeUtils.parseDateTime("2024-01-15 14:30:45");
        assertEquals(LocalDateTime.of(2024, 1, 15, 14, 30, 45), parsed);
    }
    
    @Test
    @DisplayName("Should throw exception for null datetime string")
    void testParseDateTime_Null() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> DateTimeUtils.parseDateTime(null)
        );
        assertTrue(ex.getMessage().contains("cannot be null or empty"));
    }
    
    @Test
    @DisplayName("Should throw exception for empty datetime string")
    void testParseDateTime_Empty() {
        assertThrows(
            IllegalArgumentException.class,
            () -> DateTimeUtils.parseDateTime("")
        );
    }
    
    @Test
    @DisplayName("Should throw DateTimeParseException for invalid datetime format")
    void testParseDateTime_InvalidFormat() {
        assertThrows(
            DateTimeParseException.class,
            () -> DateTimeUtils.parseDateTime("2024-01-15T14:30:45")
        );
    }
    
    // daysBetween tests
    
    @Test
    @DisplayName("Should calculate days between two dates")
    void testDaysBetween() {
        LocalDate start = LocalDate.of(2024, 1, 1);
        LocalDate end = LocalDate.of(2024, 1, 10);
        assertEquals(9, DateTimeUtils.daysBetween(start, end));
    }
    
    @Test
    @DisplayName("Should calculate negative days when end is before start")
    void testDaysBetween_NegativeDays() {
        LocalDate start = LocalDate.of(2024, 1, 10);
        LocalDate end = LocalDate.of(2024, 1, 1);
        assertEquals(-9, DateTimeUtils.daysBetween(start, end));
    }
    
    @Test
    @DisplayName("Should return zero for same dates")
    void testDaysBetween_SameDates() {
        LocalDate date = LocalDate.of(2024, 1, 15);
        assertEquals(0, DateTimeUtils.daysBetween(date, date));
    }
    
    @Test
    @DisplayName("Should throw exception for null start date in daysBetween")
    void testDaysBetween_NullStart() {
        LocalDate end = LocalDate.of(2024, 1, 10);
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> DateTimeUtils.daysBetween(null, end)
        );
        assertTrue(ex.getMessage().contains("cannot be null"));
    }
    
    @Test
    @DisplayName("Should throw exception for null end date in daysBetween")
    void testDaysBetween_NullEnd() {
        LocalDate start = LocalDate.of(2024, 1, 1);
        assertThrows(
            IllegalArgumentException.class,
            () -> DateTimeUtils.daysBetween(start, null)
        );
    }
    
    // isInPast tests
    
    @Test
    @DisplayName("Should return true for past date")
    void testIsInPast_True() {
        LocalDate pastDate = LocalDate.now().minusDays(10);
        assertTrue(DateTimeUtils.isInPast(pastDate));
    }
    
    @Test
    @DisplayName("Should return false for future date")
    void testIsInPast_False() {
        LocalDate futureDate = LocalDate.now().plusDays(10);
        assertFalse(DateTimeUtils.isInPast(futureDate));
    }
    
    @Test
    @DisplayName("Should return false for today")
    void testIsInPast_Today() {
        assertFalse(DateTimeUtils.isInPast(LocalDate.now()));
    }
    
    @Test
    @DisplayName("Should return false for null in isInPast")
    void testIsInPast_Null() {
        assertFalse(DateTimeUtils.isInPast(null));
    }
    
    // isInFuture tests
    
    @Test
    @DisplayName("Should return true for future date")
    void testIsInFuture_True() {
        LocalDate futureDate = LocalDate.now().plusDays(10);
        assertTrue(DateTimeUtils.isInFuture(futureDate));
    }
    
    @Test
    @DisplayName("Should return false for past date")
    void testIsInFuture_False() {
        LocalDate pastDate = LocalDate.now().minusDays(10);
        assertFalse(DateTimeUtils.isInFuture(pastDate));
    }
    
    @Test
    @DisplayName("Should return false for today in isInFuture")
    void testIsInFuture_Today() {
        assertFalse(DateTimeUtils.isInFuture(LocalDate.now()));
    }
    
    @Test
    @DisplayName("Should return false for null in isInFuture")
    void testIsInFuture_Null() {
        assertFalse(DateTimeUtils.isInFuture(null));
    }
    
    // isToday tests
    
    @Test
    @DisplayName("Should return true for today")
    void testIsToday_True() {
        assertTrue(DateTimeUtils.isToday(LocalDate.now()));
    }
    
    @Test
    @DisplayName("Should return false for past date in isToday")
    void testIsToday_PastDate() {
        assertFalse(DateTimeUtils.isToday(LocalDate.now().minusDays(1)));
    }
    
    @Test
    @DisplayName("Should return false for future date in isToday")
    void testIsToday_FutureDate() {
        assertFalse(DateTimeUtils.isToday(LocalDate.now().plusDays(1)));
    }
    
    @Test
    @DisplayName("Should return false for null in isToday")
    void testIsToday_Null() {
        assertFalse(DateTimeUtils.isToday(null));
    }
    
    // Edge cases and format consistency
    
    @Test
    @DisplayName("Should handle leap year dates")
    void testLeapYearDate() {
        LocalDate leapDate = LocalDate.of(2024, 2, 29);
        String formatted = DateTimeUtils.formatDate(leapDate);
        assertEquals("2024-02-29", formatted);
        
        LocalDate parsed = DateTimeUtils.parseDate("2024-02-29");
        assertEquals(leapDate, parsed);
    }
    
    @Test
    @DisplayName("Should handle year boundaries")
    void testYearBoundary() {
        LocalDate dec31 = LocalDate.of(2023, 12, 31);
        LocalDate jan1 = LocalDate.of(2024, 1, 1);
        
        assertEquals(1, DateTimeUtils.daysBetween(dec31, jan1));
    }
    
    @Test
    @DisplayName("Should handle midnight datetime")
    void testMidnightDateTime() {
        LocalDateTime midnight = LocalDateTime.of(2024, 1, 15, 0, 0, 0);
        String formatted = DateTimeUtils.formatDateTime(midnight);
        assertEquals("2024-01-15 00:00:00", formatted);
    }
}
