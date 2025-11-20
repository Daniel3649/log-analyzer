package academy.date;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.Locale;

public final class ZonedDateTimeParsers {
    private static final DateTimeFormatter NGINX_TIME_FORMATTER =
        new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .appendPattern("dd/MMM/yyyy:HH:mm:ss Z")
            .toFormatter(Locale.US);
    private static final ZoneId ZONE_ID = ZoneId.of("UTC");

    private ZonedDateTimeParsers() {}

    public static ZonedDateTime parseNginxTime(String text) {
        return parseNginxTime(text, NGINX_TIME_FORMATTER);
    }

    public static ZonedDateTime parseNginxTime(String text, DateTimeFormatter formatter) {
        return ZonedDateTime.parse(text, formatter);
    }

    public static ZonedDateTime fromLocalDate(LocalDate date, ZoneId zone) {
        if (date == null) {return null;}
        return date.atStartOfDay(zone);
    }

    public static ZonedDateTime fromLocalDate(LocalDate date) {
        return fromLocalDate(date, ZONE_ID);
    }

}
