package academy.io.input.date;

import academy.common.exceptions.DateException;
import java.time.Instant;
import java.time.LocalDate;

public final class DateValidator {
    private DateValidator() {}

    public static void validateDateRange(LocalDate from, LocalDate to) {
        if (from == null || to == null) return;

        if (!from.isBefore(to)) {
            throw new DateException("\"From\" date and time: " + from + " must be before \"to\" date and time: " + to);
        }
    }

    public static void validateDateRange(Instant from, Instant to) {
        if (from == null || to == null) return;

        if (!from.isBefore(to)) {
            throw new DateException("\"From\" date and time: " + from + " must be before \"to\" date and time: " + to);
        }
    }
}
