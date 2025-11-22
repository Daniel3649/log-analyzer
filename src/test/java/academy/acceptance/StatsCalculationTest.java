package academy.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import academy.models.logs.HttpRequest;
import academy.models.logs.NginxLog;
import academy.models.statistics.DateStats;
import academy.models.statistics.RemoteResourceStats;
import academy.models.statistics.ResponseCodeStats;
import academy.models.statistics.ResponseSizeStats;
import academy.models.statistics.TotalStats;
import academy.statistics.StatsCalculator;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class StatsCalculationTest {
    DateTimeFormatter TIME_FORMATTER = new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .appendPattern("dd/MMM/yyyy:HH:mm:ss Z")
            .toFormatter(Locale.US);

    @Test
    @DisplayName("Расчет статистики на основании локального log-файла")
    void happyPathTest() {
        // arrange
        NginxLog log1 = new NginxLog(
                "127.0.0.1",
                "frank",
                ZonedDateTime.parse("10/Oct/2000:13:55:36 +0300", TIME_FORMATTER),
                new HttpRequest("GET", "/index.html", "HTTP/1.1"),
                200,
                2321L,
                "-",
                "Mozilla");

        NginxLog log2 = new NginxLog(
                "192.168.0.1",
                "john",
                ZonedDateTime.parse("11/Oct/2000:14:00:00 +0300", TIME_FORMATTER),
                new HttpRequest("POST", "/login", "HTTP/1.1"),
                302,
                512L,
                "-",
                "curl");

        NginxLog log3 = new NginxLog(
                "124.0.1.1",
                "frank",
                ZonedDateTime.parse("11/Oct/2000:13:55:36 +0300", TIME_FORMATTER),
                new HttpRequest("GET", "/login", "HTTP/2.1"),
                200,
                2326L,
                "-",
                "Mozilla");

        NginxLog log4 = new NginxLog(
                "176.160.0.1",
                "john",
                ZonedDateTime.parse("11/Oct/2000:14:00:00 +0300", TIME_FORMATTER),
                new HttpRequest("GET", "/login", "HTTP/3.1"),
                404,
                512L,
                "-",
                "curl");

        Stream<NginxLog> logs = Stream.of(log1, log2, log3, log4);
        TotalStats expectedStats = new TotalStats(
                4,
                new ResponseSizeStats(1417.75, 2326, 2325.25),
                List.of(new RemoteResourceStats("/login", 3L), new RemoteResourceStats("/index.html", 1L)),
                List.of(new ResponseCodeStats(200, 2L), new ResponseCodeStats(404, 1L), new ResponseCodeStats(302, 1L)),
                List.of(new DateStats("2000-10-10", "Tuesday", 1, 25), new DateStats("2000-10-11", "Wednesday", 3, 75)),
                Set.of("HTTP/1.1", "HTTP/2.1", "HTTP/3.1"));
        StatsCalculator nginxStatsCalculator = new StatsCalculator();

        // act
        TotalStats actualStats = nginxStatsCalculator.calculate(logs);

        // assert
        assertThat(actualStats).isEqualTo(expectedStats);
    }
}
