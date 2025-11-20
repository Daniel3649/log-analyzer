package academy.acceptance;

import static org.junit.jupiter.api.Assertions.fail;

import academy.httpcaller.HttpCaller;
import academy.httpcaller.HttpCallersFactory;
import academy.logsource.sources.FileLogSource;
import academy.logsource.sources.HttpLogSource;
import academy.logsource.sources.LogSource;
import academy.nginx.models.HttpRequest;
import academy.nginx.models.NginxLog;
import academy.nginx.parser.NginxLogsParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class LogFileParsingTest {
    @TempDir
    Path tempDir;

    DateTimeFormatter TIME_FORMATTER = new DateTimeFormatterBuilder()
        .parseCaseInsensitive()
        .appendPattern("dd/MMM/yyyy:HH:mm:ss Z")
        .toFormatter(Locale.US);

    @Test
    @DisplayName("На вход передан валидный локальный log-файл")
    void localFileProcessingTest() throws IOException {
        //arrange
        String fileName = "logs.txt";
        Path path = tempDir.resolve(fileName);
        Files.createFile(path);
        Files.writeString(path,
            """
            127.0.0.1 - frank [10/Oct/2000:13:55:36 +0300] "GET /index.html HTTP/1.1" 200 2326 "-" "Mozilla"
            192.168.0.1 - john [11/Oct/2000:14:00:00 +0300] "POST /login HTTP/1.1" 302 512 "-" "curl"
            """,
            StandardCharsets.UTF_8);
        List<LogSource> logSources = List.of(new FileLogSource(path.toString()));

        NginxLog log1 = new NginxLog(
            "127.0.0.1",
            "frank",
            ZonedDateTime.parse("10/Oct/2000:13:55:36 +0300", TIME_FORMATTER),
            new HttpRequest("GET", "/index.html", "HTTP/1.1"),
            200,
            2326L,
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
        List<NginxLog> expectedLogs = List.of(log1, log2);

        NginxLogsParser parser = new NginxLogsParser();

        //act
        Stream<NginxLog> actualLogs = parser.parse(logSources, null, null);

        //assert
        assertThat(actualLogs.toList()).isEqualTo(expectedLogs);
    }

    @Test
    @DisplayName("На вход передан валидный удаленный log-файл")
    void remoteFileProcessingTest() {
        //arrange
        String uri =
            "https://raw.githubusercontent.com/elastic/examples/master/Common%20Data%20Formats/nginx_logs/nginx_logs";
        HttpCaller<InputStream> caller = HttpCallersFactory.getInputStream();
        List<LogSource> logSources = List.of(new HttpLogSource(uri, caller));

        NginxLog log1 = new NginxLog(
            "93.180.71.3",
            "-",
            ZonedDateTime.parse(
                "17/May/2015:08:05:32 +0000",
                TIME_FORMATTER
            ),
            new HttpRequest("GET", "/downloads/product_1", "HTTP/1.1"),
            304,
            0L,
            "-",
            "Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)"
        );

        NginxLog log2 = new NginxLog(
            "93.180.71.3",
            "-",
            ZonedDateTime.parse(
                "17/May/2015:08:05:23 +0000",
                TIME_FORMATTER
            ),
            new HttpRequest("GET", "/downloads/product_1", "HTTP/1.1"),
            304,
            0L,
            "-",
            "Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)"
        );
        List<NginxLog> expectedLogs = List.of(log1, log2);

        NginxLogsParser parser = new NginxLogsParser();

        //act
        Stream<NginxLog> actualLogs = parser.parse(logSources, null, null);

        //assert
        assertThat(actualLogs.limit(2)).isEqualTo(expectedLogs);
    }

    @Test
    @DisplayName("На вход передан валидный локальный log-файл, "
            + "часть строк в котором нужно отфильтровать по --from и --to")
    void localFileProcessingAndFilteringTest() throws IOException {
        //arrange
        String fileName = "logs.txt";
        Path path = tempDir.resolve(fileName);
        Files.createFile(path);
        Files.writeString(path,
            """
            127.0.0.1 - frank [10/Oct/2000:01:55:36 +0300] "GET /index.html HTTP/1.1" 200 2326 "-" "Mozilla"
            192.168.0.1 - john [11/Oct/2000:14:00:00 +0300] "POST /login HTTP/1.1" 302 512 "-" "curl"
            93.180.71.3 - - [17/May/2015:08:05:32 +0000] "GET /downloads/product_1 HTTP/1.1" 304 0 "-" "Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)"
            93.180.71.3 - - [17/May/2015:08:05:23 +0000] "GET /downloads/product_1 HTTP/1.1" 304 0 "-" "Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)"
            209.216.233.52 - - [28/May/2015:15:05:52 +0000] "GET /downloads/product_2 HTTP/1.1" 304 0 "-" "Debian APT-HTTP/1.3 (1.0.1ubuntu2)"
            209.216.233.52 - - [28/May/2015:15:05:41 +0000] "GET /downloads/product_2 HTTP/1.1" 304 0 "-" "Debian APT-HTTP/1.3 (1.0.1ubuntu2)"
            """,
            StandardCharsets.UTF_8);
        List<LogSource> logSources = List.of(new FileLogSource(path.toString()));

        NginxLog log1 = new NginxLog(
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
        List<NginxLog> expectedLogs = List.of(log1);
        // дата рассчитывается относительно UTC (смещение 0)
        LocalDate from = LocalDate.parse("2000-10-10", DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate to = LocalDate.parse("2000-10-11", DateTimeFormatter.ISO_LOCAL_DATE);

        NginxLogsParser parser = new NginxLogsParser();

        //act
        Stream<NginxLog> actualLogs = parser.parse(logSources, from, to);

        //assert
        assertThat(actualLogs.toList()).isEqualTo(expectedLogs);
    }

    @Test
    @DisplayName("На вход передан локальный log-файл, часть строк в котором не подходит под формат")
    void damagedLocalFileProcessingTest() throws IOException {
        //arrange
        String fileName = "logs.txt";
        Path path = tempDir.resolve(fileName);
        Files.createFile(path);
        Files.writeString(path,
            """
            127.0.0.1 - frank [10/Oct/2000:01:55:36 +0300] "GET /index.html HTTP/1.1" 200 2326 "-Mozilla"
            192.168.0.1 - john [11/Oct/2000:14:00:00 +0300] "POST /login HTTP/1.1" 302 512 "-" "curl"
            93.180.71.3 -- [17/May/2015:08:05:32 +0000] "GET /downloads/product_1 HTTP/1.1" 304 0 "-" "Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)"
            93.180.71.3 - - [17/May/2015:08:05:23 +0000] "GET /downloads/product_1 HTTP/1.1" 3040 "-" "Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)"
            209.216.233.52 - - [28/May/2015:15:05:52 +0000]GET /downloads/product_2 HTTP/1.1" 304 0 "-" "Debian APT-HTTP/1.3 (1.0.1ubuntu2)"
            209.216.233.52 - - [28/May/2015:15:05:41 +0000] "GET /downloads/product_2 HTTP/1.1 304 0 "-" "Debian APT-HTTP/1.3 (1.0.1ubuntu2)"
            192.168.0.1 - john 11/Oct/2000:14:00:00 +0300 "POST /login HTTP/1.1" 302 512 "-" "curl"
            """,
            StandardCharsets.UTF_8);
        List<LogSource> logSources = List.of(new FileLogSource(path.toString()));

        NginxLog log1 = new NginxLog(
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
        List<NginxLog> expectedLogs = List.of(log1);

        NginxLogsParser parser = new NginxLogsParser();

        //act
        Stream<NginxLog> actualLogs = parser.parse(logSources, null, null);

        //assert
        assertThat(actualLogs.toList()).isEqualTo(expectedLogs);
    }
}
