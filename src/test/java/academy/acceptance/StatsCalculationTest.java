package academy.acceptance;

import static org.junit.jupiter.api.Assertions.fail;

import academy.nginx.models.HttpRequest;
import academy.nginx.models.NginxLog;
import academy.nginx.statistics.NginxStatsCalculator;
import academy.nginx.statistics.models.DateStats;
import academy.nginx.statistics.models.ResourceStats;
import academy.nginx.statistics.models.ResponseCodeStats;
import academy.nginx.statistics.models.ResponseSizeStats;
import academy.nginx.statistics.models.TotalNginxStats;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class StatsCalculationTest {
    DateTimeFormatter TIME_FORMATTER = new DateTimeFormatterBuilder()
        .parseCaseInsensitive()
        .appendPattern("dd/MMM/yyyy:HH:mm:ss Z")
        .toFormatter(Locale.US);

    @Test
    @DisplayName("Расчет статистики на основании локального log-файла")
    void happyPathTest() {
        //arrange
        NginxLog log1 = new NginxLog(
            "127.0.0.1",
            "frank",
            ZonedDateTime.parse("10/Oct/2000:13:55:36 +0300", TIME_FORMATTER),
            new HttpRequest("GET", "/index.html", "HTTP/1.1"),
            200,
            2321L,
            "-",
            "Mozilla"
        );

        NginxLog log2 = new NginxLog(
            "192.168.0.1",
            "john",
            ZonedDateTime.parse(
                "11/Oct/2000:14:00:00 +0300",
                TIME_FORMATTER
            ),
            new HttpRequest("POST", "/login", "HTTP/1.1"),
            302,
            512L,
            "-",
            "curl"
        );

        NginxLog log3 = new NginxLog(
            "124.0.1.1",
            "frank",
            ZonedDateTime.parse("11/Oct/2000:13:55:36 +0300", TIME_FORMATTER),
            new HttpRequest("GET", "/login", "HTTP/2.1"),
            200,
            2326L,
            "-",
            "Mozilla"
        );

        NginxLog log4 = new NginxLog(
            "176.160.0.1",
            "john",
            ZonedDateTime.parse(
                "11/Oct/2000:14:00:00 +0300",
                TIME_FORMATTER
            ),
            new HttpRequest("GET", "/login", "HTTP/3.1"),
            404,
            512L,
            "-",
            "curl"
        );

        Stream<NginxLog> logs = Stream.of(log1, log2, log3, log4);
        TotalNginxStats expectedStats = new TotalNginxStats(4,
            new ResponseSizeStats(1417.75, 2326L, 2326L),
            List.of(new ResourceStats("/login", 3L),
                new ResourceStats("/index.html", 1L)),
            List.of(new ResponseCodeStats(200, 2L), new ResponseCodeStats(302, 1L),
                new ResponseCodeStats(404, 1L)),
            List.of(new DateStats(LocalDate.of(2000, 10, 10), DayOfWeek.TUESDAY, 1, 25),
                new DateStats(LocalDate.of(2000, 10, 11), DayOfWeek.WEDNESDAY, 3, 75)),
            List.of("HTTP/1.1", "HTTP/2.1", "HTTP/3.1")
            );
        NginxStatsCalculator nginxStatsCalculator = new NginxStatsCalculator();

        //act
        TotalNginxStats actualStats = nginxStatsCalculator.calculate(logs);

        //assert
        assertThat(actualStats).isEqualTo(expectedStats);
    }
}
