package academy.io.input.date;

import academy.common.exceptions.DateException;
import java.time.Instant;
import java.time.LocalDate;

public final class DateValidator {
    private DateValidator() {}

    public static void validateDateRange(LocalDate from, LocalDate to) {
        validateRange(from, to);
    }

    public static void validateDateRange(Instant from, Instant to) {
        validateRange(from, to);
    }

    private static <T extends Comparable<T>> void validateRange(T from, T to) {
        if (from == null || to == null) {
            return;
        }
        if (from.compareTo(to) >= 0) {
            throw new DateException("\"From\" value: " + from + " must be before \"to\" value: " + to);
        }
    }
}
