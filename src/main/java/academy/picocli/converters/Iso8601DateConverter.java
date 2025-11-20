package academy.picocli.converters;

import academy.date.ZonedDateTimeParsers;
import picocli.CommandLine;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class Iso8601DateConverter implements CommandLine.ITypeConverter<LocalDate> {
    @Override
    public LocalDate convert(String value) throws Exception {
        try {
            return LocalDate.parse(value, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            throw new CommandLine.TypeConversionException(
                "Incorrect date format '" + value
                    + "'. Expected ISO-8601, for example: 2025-11-19");
        }
    }
}
