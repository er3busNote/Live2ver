package com.live2ver.web.global.common.utils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;

public final class DateUtil {
    private static final String DATE_PATTERN = "yyyy-MM-dd";
    private static final String DATE_FORMAT = "yyyyMMdd";
    private static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm";
    private static final String DATE_TIME_ISO_UTC_PATTERN = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
    private static final String DATE_TIME_LOCAL_TIME_ZONE_PATTERN = "yyyy-MM-dd'T'HH:mm:ss";
    private static final String DATE_TIME_FORMAT = "yyyyMMddHHmmss";
    private DateUtil() {}
    public static String getCurrentDate() { return getCurrentDate(DATE_FORMAT); }
    public static String getCurrentDate(String pattern) { return LocalDate.now().format(DateTimeFormatter.ofPattern(pattern)); }
    public static String getCurrentDateTime() { return getCurrentDateTime(DATE_TIME_FORMAT); }
    public static String getCurrentDateTime(String pattern) { return LocalDateTime.now().format(DateTimeFormatter.ofPattern(pattern)); }
    public static Date getDate(int year, int month, int date) {
        Calendar calendar = Calendar.getInstance(); calendar.set(year, month - 1, date); return new Date(calendar.getTimeInMillis());
    }
    public static String toUtcString(Date targetDate) {
        return targetDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime().format(DateTimeFormatter.ofPattern(DATE_TIME_ISO_UTC_PATTERN));
    }
    public static LocalDate toLocalDate(Date targetDate) { return Instant.ofEpochMilli(targetDate.getTime()).atZone(ZoneId.systemDefault()).toLocalDate(); }
    public static String toLocalString(Date targetDate) {
        return targetDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime().format(DateTimeFormatter.ofPattern(DATE_TIME_LOCAL_TIME_ZONE_PATTERN));
    }
    public static LocalDateTime toLocalDateTime(Date targetDate) { return targetDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime(); }
    public static long daysBetween(String startDateStr, String endDateStr, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return ChronoUnit.DAYS.between(LocalDate.parse(startDateStr, formatter), LocalDate.parse(endDateStr, formatter));
    }
    public static long daysBetween(LocalDate endDate) { return ChronoUnit.DAYS.between(LocalDate.now(), endDate); }
    public static String addDays(String dateStr, int days, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern); return LocalDate.parse(dateStr, formatter).plusDays(days).format(formatter);
    }
    public static String addMonths(String dateStr, int months, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern); return LocalDate.parse(dateStr, formatter).plusMonths(months).format(formatter);
    }
    public static boolean isToday(String dateStr, String pattern) { return LocalDate.now().isEqual(LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(pattern))); }
    public static boolean isWithinRange(String dateStr, String startDateStr, String endDateStr, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        LocalDate value = LocalDate.parse(dateStr, formatter), start = LocalDate.parse(startDateStr, formatter), end = LocalDate.parse(endDateStr, formatter);
        return !value.isBefore(start) && !value.isAfter(end);
    }
    public static boolean isSameDate(String dateStr1, String dateStr2, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern); return LocalDate.parse(dateStr1, formatter).isEqual(LocalDate.parse(dateStr2, formatter));
    }
    public static void main(String[] args) {
        System.out.println("현재 날짜 - " + getCurrentDate());
        System.out.println("현재 날짜 - " + getCurrentDate(DATE_PATTERN));
        System.out.println("현재 날짜/시간 - " + getCurrentDateTime());
        System.out.println("현재 날짜/시간 - " + getCurrentDateTime(DATE_TIME_PATTERN));
        System.out.println("두 날짜 간의 차이 - " + daysBetween("2024-10-24", "2024-10-30", DATE_PATTERN));
        System.out.println("추가된 일수 - " + addDays("2024-10-24", 2, DATE_PATTERN));
        System.out.println("추가된 월수 - " + addMonths("2024-10-24", 2, DATE_PATTERN));
        System.out.println("오늘 날짜 여부 - " + isToday("2024-11-03", DATE_PATTERN));
        System.out.println("지정된 날짜 포함 여부 - " + isWithinRange("2024-11-03", "2024-11-02", "2024-11-04", DATE_PATTERN));
        System.out.println("두 날짜가 같은 지 여부 - " + isSameDate("2024-11-02", "2024-11-03", DATE_PATTERN));
    }
}
