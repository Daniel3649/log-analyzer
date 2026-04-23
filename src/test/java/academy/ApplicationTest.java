package academy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.models.reports.JsonReport;
import academy.models.statistics.DateStats;
import academy.models.statistics.RemoteResourceStats;
import academy.models.statistics.ResponseCodeStats;
import academy.models.statistics.ResponseSizeStats;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

public class ApplicationTest {
    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Базовая проверка работоспособности программы")
    void happyPathTest() throws IOException {
        // assert
        Path logFile = tempDir.resolve("access.log");
        String logLine = "93.180.71.3 - - [17/May/2015:08:05:32 +0000] "
                + "\"GET /downloads/product_1 HTTP/1.1\" 304 0 "
                + "\"-\" \"Debian APT-HTTP/1.3 (0.8.16)\"";
        Files.writeString(logFile, logLine + System.lineSeparator(), StandardCharsets.UTF_8);

        Path outputFile = tempDir.resolve("stats.json");

        String[] args = {
            "--path", logFile.toString(),
            "--from", "2015-05-17",
            "--to", "2015-05-18",
            "--format", "JSON",
            "--output", outputFile.toString()
        };

        // act
        int exitCode = new CommandLine(new Application()).execute(args);

        // assert
        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputFile));
        assertTrue(Files.size(outputFile) > 0);

        String json = Files.readString(outputFile, StandardCharsets.UTF_8);
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        JsonReport report = mapper.readValue(json, JsonReport.class);

        ResponseSizeStats sizeStats = new ResponseSizeStats(0, 0, 0);
        assertThat(report.responseSizeInBytes()).isEqualTo(sizeStats);

        assertEquals(1, report.totalRequestsCount());
        assertEquals(0, report.responseSizeInBytes().average());
        assertEquals(0, report.responseSizeInBytes().max());
        assertEquals(0, report.responseSizeInBytes().p95());

        RemoteResourceStats resourceStats = new RemoteResourceStats("/downloads/product_1", 1L);
        assertThat(report.resources()).contains(resourceStats);
        assertThat(report.resources().size()).isEqualTo(1);

        ResponseCodeStats responseCodeStats = new ResponseCodeStats(304, 1);
        assertThat(report.responseCodes()).contains(responseCodeStats);
        assertThat(report.responseCodes().size()).isEqualTo(1);

        DateStats expectedDateStats = new DateStats("2015-05-17", "Sunday", 1, 100);
        assertThat(report.requestsPerDate()).contains(expectedDateStats);
        assertThat(report.requestsPerDate().size()).isEqualTo(1);

        assertThat(report.uniqueProtocols()).contains("HTTP/1.1");
        assertThat(report.uniqueProtocols().size()).isEqualTo(1);
    }
}
