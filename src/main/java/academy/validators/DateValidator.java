package academy.validators;

import academy.exceptions.DateException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZonedDateTime;

public final class DateValidator {
    private DateValidator() {}

    public static void validateDateRange(LocalDate from, LocalDate to) {
        if (from == null || to == null) return;

        if (!from.isBefore(to)) {
            throw new DateException("\"From\" date and time: " +
                from + " must be before \"to\" date and time: " + to);
        }
    }

    public static void validateDateRange(Instant from, Instant to) {
        if (from == null || to == null) return;

        if (!from.isBefore(to)) {
            throw new DateException("\"From\" date and time: " +
                from + " must be before \"to\" date and time: " + to);
        }
    }
}
