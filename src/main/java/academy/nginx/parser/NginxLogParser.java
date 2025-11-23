package academy.nginx.parser;

import academy.config.DateTimeFormats;
import academy.models.logs.HttpRequest;
import academy.models.logs.NginxLog;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class NginxLogParser {
    private static final Pattern LOG_PATTERN =
            Pattern.compile("^(?<remoteAddr>\\S+)\\s+-\\s+(?<remoteUser>\\S+)\\s+\\[(?<dateTime>[^]]+)"
                    + "]\\s+\"(?<request>[^\"]*)\"\\s+(?<status>\\d{3})\\s+(?<bodyBytesSent>\\d+)\\s+\"("
                    + "?<httpReferer>[^\"]*)\"\\s+\"(?<userAgent>[^\"]*)\"$");

    private static final Logger LOGGER = LogManager.getLogger(NginxLogParser.class);

    public static Stream<NginxLog> parse(Stream<String> lines, Predicate<ZonedDateTime> filter) {
        return lines.flatMap(line -> parseLine(line, filter).stream());
    }

    private static Optional<NginxLog> parseLine(String line, Predicate<ZonedDateTime> filter) {
        return matchLine(line).flatMap(matcher -> parseAndFilterTime(matcher, filter, line)
                .flatMap(dateTime -> parseRequest(matcher, line).flatMap(request -> parseStatus(matcher, line)
                        .flatMap(status -> parseBodyBytesSent(matcher, line).map(bodyBytesSent -> {
                            String remoteAddr = matcher.group("remoteAddr");
                            String remoteUser = matcher.group("remoteUser");
                            String httpReferer = matcher.group("httpReferer");
                            String userAgent = matcher.group("userAgent");

                            return new NginxLog(
                                    remoteAddr,
                                    remoteUser,
                                    dateTime,
                                    request,
                                    status,
                                    bodyBytesSent,
                                    httpReferer,
                                    userAgent);
                        })))));
    }

    private static Optional<Matcher> matchLine(String log) {
        Matcher matcher = LOG_PATTERN.matcher(log);
        if (!matcher.matches()) {
            LOGGER.warn("Failed to parse log line: {}. Incorrect line format", log);
            return Optional.empty();
        }
        return Optional.of(matcher);
    }

    private static Optional<ZonedDateTime> parseAndFilterTime(
            Matcher matcher, Predicate<ZonedDateTime> filter, String log) {
        String dateTimeRaw = matcher.group("dateTime");

        return parseDateTime(log, dateTimeRaw).filter(dateTime -> inDateTimeRange(filter, log, dateTime));
    }

    private static Optional<ZonedDateTime> parseDateTime(String log, String dateTimeRaw) {
        try {
            ZonedDateTime dateTime = ZonedDateTime.parse(dateTimeRaw, DateTimeFormats.NGINX_LOG_DATETIME_FORMATTER);
            return Optional.of(dateTime);
        } catch (DateTimeParseException e) {
            LOGGER.warn("Failed to parse log line: {}. Incorrect date format: {}", log, dateTimeRaw);
            return Optional.empty();
        }
    }

    private static boolean inDateTimeRange(Predicate<ZonedDateTime> filter, String log, ZonedDateTime dateTime) {
        if (!filter.test(dateTime)) {
            LOGGER.warn("Skipping log line: {}. Date out of interval: {}", log, dateTime);
            return false;
        }
        return true;
    }

    private static Optional<HttpRequest> parseRequest(Matcher matcher, String line) {
        String requestInString = matcher.group("request");

        Optional<HttpRequest> request = HttpRequest.parse(requestInString);
        if (request.isEmpty()) {
            LOGGER.warn("Failed to parse log line: {}. Incorrect request format: {}", line, requestInString);
            return Optional.empty();
        }

        return request;
    }

    private static Optional<Integer> parseStatus(Matcher matcher, String line) {
        String statusInString = matcher.group("status");

        int status;
        try {
            status = Integer.parseInt(statusInString);
        } catch (NumberFormatException ex) {
            LOGGER.warn("Failed to parse log line: {}. Incorrect status format: {}", line, statusInString);
            return Optional.empty();
        }

        return Optional.of(status);
    }

    private static Optional<Long> parseBodyBytesSent(Matcher matcher, String line) {
        String bodyBytesSentInString = matcher.group("bodyBytesSent");

        long bytesSent;
        try {
            bytesSent = Long.parseLong(bodyBytesSentInString);
        } catch (NumberFormatException ex) {
            LOGGER.warn("Failed to parse log line: {}. Incorrect body bytes format: {}", line, bodyBytesSentInString);
            return Optional.empty();
        }

        return Optional.of(bytesSent);
    }
}
