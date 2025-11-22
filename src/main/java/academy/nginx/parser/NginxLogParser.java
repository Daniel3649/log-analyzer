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
            Pattern.compile("^(?<remoteAddr>\\S+)\\s+-\\s+(?<remoteUser>\\S+)\\s+\\[(?<timeLocal>[^]]+)"
                    + "]\\s+\"(?<request>[^\"]*)\"\\s+(?<status>\\d{3})\\s+(?<bodyBytesSent>\\d+)\\s+\"("
                    + "?<httpReferer>[^\"]*)\"\\s+\"(?<userAgent>[^\"]*)\"$");
    private static final Logger logger = LogManager.getLogger(NginxLogParser.class);

    public Stream<NginxLog> parse(Stream<String> lines, Predicate<ZonedDateTime> filter) {
        return lines.map(line -> parseLine(line, filter)).flatMap(Optional::stream);
    }

    private static Optional<NginxLog> parseLine(String line, Predicate<ZonedDateTime> filter) {
        Matcher matcher = matchLine(line).orElse(null);
        if (matcher == null) {
            return Optional.empty();
        }

        ZonedDateTime timeLocal = parseAndFilterTime(matcher, filter, line).orElse(null);
        if (timeLocal == null) {
            return Optional.empty();
        }

        HttpRequest request = parseRequest(matcher, line).orElse(null);
        if (request == null) {
            return Optional.empty();
        }

        Integer status = parseStatus(matcher, line).orElse(null);
        if (status == null) {
            return Optional.empty();
        }

        Long bodyBytesSent = parseBodyBytesSent(matcher, line).orElse(null);
        if (bodyBytesSent == null) {
            return Optional.empty();
        }

        String remoteAddr = matcher.group("remoteAddr");
        String remoteUser = matcher.group("remoteUser");
        String httpReferer = matcher.group("httpReferer");
        String userAgent = matcher.group("userAgent");

        return Optional.of(new NginxLog(
                remoteAddr, remoteUser, timeLocal, request, status, bodyBytesSent, httpReferer, userAgent));
    }

    private static Optional<Matcher> matchLine(String line) {
        Matcher matcher = LOG_PATTERN.matcher(line);
        if (!matcher.matches()) {
            logger.warn("Failed to parse log line: {}. Incorrect line format", line);
            return Optional.empty();
        }
        return Optional.of(matcher);
    }

    private static Optional<ZonedDateTime> parseAndFilterTime(
            Matcher matcher, Predicate<ZonedDateTime> filter, String line) {
        String timeLocalRaw = matcher.group("timeLocal");

        ZonedDateTime timeLocal;
        try {
            timeLocal = ZonedDateTime.parse(timeLocalRaw, DateTimeFormats.NGINX_LOG_DATETIME_FORMATTER);
        } catch (DateTimeParseException e) {
            logger.warn("Failed to parse log line: {}. Incorrect date format: {}", line, timeLocalRaw);
            return Optional.empty();
        }

        if (!filter.test(timeLocal)) {
            logger.warn("Failed to parse log line: {}. Date out of interval: {}", line, timeLocalRaw);
            return Optional.empty();
        }

        return Optional.of(timeLocal);
    }

    private static Optional<HttpRequest> parseRequest(Matcher matcher, String line) {
        String requestInString = matcher.group("request");

        Optional<HttpRequest> request = HttpRequest.parse(requestInString);
        if (request.isEmpty()) {
            logger.warn("Failed to parse log line: {}. Incorrect request format: {}", line, requestInString);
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
            logger.warn("Failed to parse log line: {}. Incorrect status format: {}", line, statusInString);
            return Optional.empty();
        }

        return Optional.of(status);
    }

    private static Optional<Long> parseBodyBytesSent(Matcher matcher, String line) {
        String bodyBytesSentInString = matcher.group("bodyBytesSent");

        long status;
        try {
            status = Integer.parseInt(bodyBytesSentInString);
        } catch (NumberFormatException ex) {
            logger.warn("Failed to parse log line: {}. Incorrect body bytes format: {}", line, bodyBytesSentInString);
            return Optional.empty();
        }

        return Optional.of(status);
    }
}
