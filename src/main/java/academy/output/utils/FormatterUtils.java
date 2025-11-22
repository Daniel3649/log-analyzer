package academy.output.utils;

import academy.date.DateTimeFormats;
import java.time.LocalDate;

public final class FormatterUtils {
    private FormatterUtils() {}

    public static String buildPeriodLine(LocalDate from, LocalDate to) {
        if (from == null && to == null) {
            return "_Period: not specified (all records used)_";
        }
        if (from != null && to != null) {
            return "_Period: from %s to %s_"
                .formatted(formatDate(from), formatDate(to));
        }
        if (from != null) {
            return "_Period: from %s_".formatted(formatDate(from));
        }
        return "_Period: until %s_".formatted(formatDate(to));
    }

    public static String formatDouble(double value) {
        return String.format("%.2f", value);
    }

    public static String formatDate(LocalDate date) {
        return DateTimeFormats.ISO_LOCAL_DATE_FORMATTER.format(date);
    }
}
