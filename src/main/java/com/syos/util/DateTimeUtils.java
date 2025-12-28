package com.syos.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * Utility class for date and time operations.
 * 
 * <p>This class provides common date/time formatting, parsing, and calculation methods
 * used throughout the application.</p>
 * 
 * <p><strong>SOLID Principle:</strong> SRP - Handles only date/time operations</p>
 * 
 * @author SYOS Development Team
 * @version 1.0.0
 */
public class DateTimeUtils {
    
    public static final DateTimeFormatter DATE_FORMAT = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DATETIME_FORMAT = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter DISPLAY_DATE_FORMAT = 
        DateTimeFormatter.ofPattern("dd MMM yyyy");
    public static final DateTimeFormatter DISPLAY_DATETIME_FORMAT = 
        DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    
    /**
     * Private constructor to prevent instantiation.
     */
    private DateTimeUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
    
    /**
     * Formats a LocalDate to string using the default format.
     * 
     * @param date the date to format
     * @return formatted date string
     */
    public static String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FORMAT) : "";
    }
    
    /**
     * Formats a LocalDateTime to string using the default format.
     * 
     * @param dateTime the datetime to format
     * @return formatted datetime string
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(DATETIME_FORMAT) : "";
    }
    
    /**
     * Formats a LocalDate for display purposes.
     * 
     * @param date the date to format
     * @return formatted date string for display
     */
    public static String formatDateForDisplay(LocalDate date) {
        return date != null ? date.format(DISPLAY_DATE_FORMAT) : "";
    }
    
    /**
     * Formats a LocalDateTime for display purposes.
     * 
     * @param dateTime the datetime to format
     * @return formatted datetime string for display
     */
    public static String formatDateTimeForDisplay(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(DISPLAY_DATETIME_FORMAT) : "";
    }
    
    /**
     * Parses a date string to LocalDate.
     * 
     * @param dateString the date string to parse
     * @return the parsed LocalDate
     * @throws DateTimeParseException if parsing fails
     */
    public static LocalDate parseDate(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) {
            throw new IllegalArgumentException("Date string cannot be null or empty");
        }
        return LocalDate.parse(dateString, DATE_FORMAT);
    }
    
    /**
     * Parses a datetime string to LocalDateTime.
     * 
     * @param dateTimeString the datetime string to parse
     * @return the parsed LocalDateTime
     * @throws DateTimeParseException if parsing fails
     */
    public static LocalDateTime parseDateTime(String dateTimeString) {
        if (dateTimeString == null || dateTimeString.trim().isEmpty()) {
            throw new IllegalArgumentException("DateTime string cannot be null or empty");
        }
        return LocalDateTime.parse(dateTimeString, DATETIME_FORMAT);
    }
    
    /**
     * Calculates days between two dates.
     * 
     * @param startDate the start date
     * @param endDate the end date
     * @return the number of days between dates
     */
    public static long daysBetween(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Dates cannot be null");
        }
        return ChronoUnit.DAYS.between(startDate, endDate);
    }
    
    /**
     * Checks if a date is in the past.
     * 
     * @param date the date to check
     * @return true if date is before today, false otherwise
     */
    public static boolean isInPast(LocalDate date) {
        return date != null && date.isBefore(LocalDate.now());
    }
    
    /**
     * Checks if a date is in the future.
     * 
     * @param date the date to check
     * @return true if date is after today, false otherwise
     */
    public static boolean isInFuture(LocalDate date) {
        return date != null && date.isAfter(LocalDate.now());
    }
    
    /**
     * Checks if a date is today.
     * 
     * @param date the date to check
     * @return true if date is today, false otherwise
     */
    public static boolean isToday(LocalDate date) {
        return date != null && date.isEqual(LocalDate.now());
    }
    
    /**
     * Gets the start of today.
     * 
     * @return LocalDateTime at start of today (00:00:00)
     */
    public static LocalDateTime getStartOfToday() {
        return LocalDate.now().atStartOfDay();
    }
    
    /**
     * Gets the end of today.
     * 
     * @return LocalDateTime at end of today (23:59:59)
     */
    public static LocalDateTime getEndOfToday() {
        return LocalDate.now().atTime(23, 59, 59);
    }
    
    /**
     * Adds days to a date.
     * 
     * @param date the base date
     * @param daysToAdd the number of days to add
     * @return the new date
     */
    public static LocalDate addDays(LocalDate date, long daysToAdd) {
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        return date.plusDays(daysToAdd);
    }
    
    /**
     * Checks if a date is within N days from today.
     * 
     * @param date the date to check
     * @param days the number of days
     * @return true if within range, false otherwise
     */
    public static boolean isWithinDaysFromNow(LocalDate date, int days) {
        if (date == null) {
            return false;
        }
        LocalDate threshold = LocalDate.now().plusDays(days);
        return !date.isAfter(threshold) && !date.isBefore(LocalDate.now());
    }
}
