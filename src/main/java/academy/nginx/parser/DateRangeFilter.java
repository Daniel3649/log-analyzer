package academy.nginx.parser;

import academy.config.DateTimeFormats;
import academy.io.input.date.DateValidator;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Objects;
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

    public static DateRangeFilter createWithAppZoneId(LocalDate from, LocalDate to) {
        ZonedDateTime fromZdt = (from == null) ? null : from.atStartOfDay(DateTimeFormats.APP_ZONE_ID);
        ZonedDateTime toZdt = (to == null) ? null : to.atStartOfDay(DateTimeFormats.APP_ZONE_ID);
        return create(fromZdt, toZdt);
    }

    private static DateRangeFilter create(ZonedDateTime fromInclusive, ZonedDateTime toInclusive) {
        Instant fromInstant = (fromInclusive == null) ? null : fromInclusive.toInstant();
        Instant toInstant =
                (toInclusive == null) ? null : toInclusive.plusDays(ONE_DAY).toInstant();
        return new DateRangeFilter(fromInstant, toInstant);
    }

    @Override
    public boolean test(ZonedDateTime value) {
        Objects.requireNonNull(value, "value must not be null");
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
