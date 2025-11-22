package academy.nginx.parser;

import academy.config.DateTimeFormats;
import academy.io.input.date.DateValidator;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.function.Predicate;

public final class DateRangeFilter implements Predicate<ZonedDateTime> {
    private final Instant fromInclusive;
    private final Instant toExclusive;
    private static final int ONE_DAY = 1;

    private DateRangeFilter(Instant fromInclusive, Instant toExclusive) {
        DateValidator.validateDateRange(fromInclusive, toExclusive);
        this.fromInclusive = fromInclusive;
        this.toExclusive = toExclusive;
    }

    public static DateRangeFilter createWithUTCZoneId(LocalDate from, LocalDate to) {
        ZonedDateTime fromZonedDateTime = null;
        ZonedDateTime toZonedDateTime = null;
        if (from != null) fromZonedDateTime = from.atStartOfDay(DateTimeFormats.APP_ZONE_ID);
        if (to != null) toZonedDateTime = to.atStartOfDay(DateTimeFormats.APP_ZONE_ID);
        return create(fromZonedDateTime, toZonedDateTime);
    }

    private static DateRangeFilter create(ZonedDateTime fromInclusive, ZonedDateTime toInclusive) {
        Instant fromInclusiveInstant = null;
        Instant toExclusiveInstant = null;

        if (fromInclusive != null) {
            fromInclusiveInstant = fromInclusive.toInstant();
        }

        // по условию from и to являются границами временного интервала [from, to].
        // Для дальнейшего удобства к to прибавляется 1 день и рассматривается полуинтервал [from, toInclusive + 1)
        if (toInclusive != null) {
            toExclusiveInstant = toInclusive.plusDays(ONE_DAY).toInstant();
        }

        return new DateRangeFilter(fromInclusiveInstant, toExclusiveInstant);
    }

    @Override
    public boolean test(ZonedDateTime value) {
        Instant instant = value.toInstant();
        return isWithinRange(instant);
    }

    private boolean isWithinRange(Instant value) {
        if (fromInclusive != null && value.isBefore(fromInclusive)) {
            return false;
        }
        return toExclusive == null || value.isBefore(toExclusive);
    }
}
