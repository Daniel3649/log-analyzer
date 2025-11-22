package academy.nginx.parser;

import academy.logger.MessageLogFormatter;
import academy.logsource.sources.LogSource;
import academy.nginx.models.NginxLog;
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
    private static final NginxLogParser LOG_PARSER = new NginxLogParser();
    private static final Logger logger = LogManager.getLogger(NginxLogsParser.class);

    public Stream<NginxLog> parse(List<LogSource> logSources, LocalDate from, LocalDate to) {
        Predicate<ZonedDateTime> filter = DateRangeFilter.createWithUTCZoneId(from, to);

        return logSources.stream().flatMap(logSource -> {
            try {
                logger.info(
                        "Trying to parse logs in {} {}",
                        logSource.getPath(),
                        MessageLogFormatter.getDateInterval(from, to));

                Stream<String> logRaws = logSource.lines();
                Stream<NginxLog> parsed = LOG_PARSER.parse(logRaws, filter);

                logger.info(
                        "Parsing of logs in {} {} is passed",
                        logSource.getPath(),
                        MessageLogFormatter.getDateInterval(from, to));
                return parsed.onClose(logRaws::close);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }
}
