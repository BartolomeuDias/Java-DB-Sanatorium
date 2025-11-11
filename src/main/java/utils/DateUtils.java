package utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public final class DateUtils {
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat TIMESTAMP_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    private DateUtils() {}

    public static String formatDate(Date date) {
        return date != null ? DATE_FORMAT.format(date) : "null";
    }

    public static String formatTimestamp(Date date) {
        return date != null ? TIMESTAMP_FORMAT.format(date) : "null";
    }

    public static Date parseDate(String str) throws ParseException {
        return str.isEmpty() ? null : DATE_FORMAT.parse(str);
    }

    public static Date parseTimestamp(String str) throws ParseException {
        return str.isEmpty() ? null : TIMESTAMP_FORMAT.parse(str);
    }
}