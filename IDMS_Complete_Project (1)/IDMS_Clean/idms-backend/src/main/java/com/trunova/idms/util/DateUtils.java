package com.trunova.idms.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateUtils {

    private static final DateTimeFormatter DISPLAY_FORMAT =
        DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private static final DateTimeFormatter DATE_ONLY =
        DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public static String formatDisplay(LocalDateTime dt) {
        return dt != null ? dt.format(DISPLAY_FORMAT) : "";
    }

    public static String formatDateOnly(LocalDateTime dt) {
        return dt != null ? dt.format(DATE_ONLY) : "";
    }

    public static LocalDateTime thirtyDaysAgo() {
        return LocalDateTime.now().minusDays(30);
    }

    public static LocalDateTime startOfDay(LocalDateTime dt) {
        return dt != null ? dt.toLocalDate().atStartOfDay() : null;
    }
}
