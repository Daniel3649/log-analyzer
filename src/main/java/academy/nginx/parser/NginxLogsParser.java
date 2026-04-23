package academy.nginx.parser;

import academy.io.input.source.LogSource;
import academy.logger.MessageLogFormatter;
import academy.models.logs.NginxLog;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class NginxLogsParser {
    private static final Logger LOGGER = LogManager.getLogger(NginxLogsParser.class);

    public Stream<NginxLog> parse(List<LogSource> logSources, LocalDate from, LocalDate to) {
        Predicate<ZonedDateTime> filter = DateRangeFilter.createWithAppZoneId(from, to);
        return logSources.stream().flatMap(source -> parseSource(source, filter, from, to));
    }

    private Stream<NginxLog> parseSource(
            LogSource logSource, Predicate<ZonedDateTime> filter, LocalDate from, LocalDate to) {
        Stream<String> logRaws = Stream.empty();
        try {
            LOGGER.info(
                    "Trying to parse logs in {} {}",
                    logSource.getPath(),
                    MessageLogFormatter.getDateInterval(from, to));

            logRaws = logSource.lines();
            Stream<NginxLog> parsed = NginxLogParser.parse(logRaws, filter);

            LOGGER.info(
                    "Parsing of logs in {} {} is passed",
                    logSource.getPath(),
                    MessageLogFormatter.getDateInterval(from, to));

            return parsed.onClose(logRaws::close);
        } catch (IOException e) {
            LOGGER.error("Failed to read data from logs in {}", logSource.getPath());
            logRaws.close();
            throw new UncheckedIOException(e);
        }
    }
}
