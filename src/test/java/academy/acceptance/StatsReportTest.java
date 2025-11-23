package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.io.input.source.LocalFileLogSource;
import academy.io.input.source.LogSource;
import academy.io.output.service.WriterService;
import academy.models.context.OutputContext;
import academy.models.files.OutputLocalFileExtension;
import academy.models.reports.JsonReport;
import academy.models.statistics.DateStats;
import academy.models.statistics.RemoteResourceStats;
import academy.models.statistics.ResponseCodeStats;
import academy.models.statistics.ResponseSizeStats;
import academy.models.statistics.TotalStats;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class StatsReportTest {
    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Сохранение статистики в формате JSON")
    void jsonTest() throws IOException {
        // assert
        Path path = Path.of("/var/log/nginx/access.log");
        LogSource logger = new LocalFileLogSource(path);
        List<LogSource> files = List.of(logger);

        ResponseSizeStats sizeStats = new ResponseSizeStats(10.0, 20, 18.0);

        List<RemoteResourceStats> resources = List.of(new RemoteResourceStats("/index.html", 100L));

        List<ResponseCodeStats> codes = List.of(new ResponseCodeStats(200, 90), new ResponseCodeStats(404, 10));

        List<DateStats> dates = List.of(new DateStats("2015-05-17", "Sunday", 100, 100.0));

        Set<String> protocols = Set.of("HTTP/1.1", "HTTP/2.0");

        TotalStats totalStats = new TotalStats(100, sizeStats, resources, codes, dates, protocols);

        LocalDate from = LocalDate.parse("2015-05-17");
        LocalDate to = LocalDate.parse("2015-05-18");
        OutputContext context = new OutputContext(files, totalStats, from, to);

        Path outputFile = tempDir.resolve("stats.json");

        WriterService writerService = new WriterService();

        // act
        writerService.write(OutputLocalFileExtension.JSON, context, outputFile);

        // assert
        String json = Files.readString(outputFile, StandardCharsets.UTF_8);
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        JsonReport report = mapper.readValue(json, JsonReport.class);

        assertTrue(Files.exists(outputFile));

        assertFalse(json.isBlank());

        assertEquals(context.totalNginxStats().totalRequestsCount(), report.totalRequestsCount());
        assertEquals(context.totalNginxStats().responseSizeInBytes(), report.responseSizeInBytes());
        assertEquals(context.totalNginxStats().resources(), report.resources());
        assertEquals(context.totalNginxStats().responseCodes(), report.responseCodes());
        assertEquals(context.totalNginxStats().requestsPerDate(), report.requestsPerDate());
        assertEquals(context.totalNginxStats().uniqueProtocols(), report.uniqueProtocols());

        List<String> expectedFiles =
                context.files().stream().map(LogSource::getDisplayName).toList();

        assertEquals(expectedFiles, report.files());
    }

    @Test
    @DisplayName("Сохранение статистики в формате MARKDOWN")
    void markdownTest() throws IOException {
        // assert
        Path path = Path.of("/var/log/nginx/access.log");
        LogSource logger = new LocalFileLogSource(path);
        List<LogSource> files = List.of(logger);

        ResponseSizeStats sizeStats = new ResponseSizeStats(10.0, 20, 18.0);

        List<RemoteResourceStats> resources = List.of(new RemoteResourceStats("/index.html", 100L));

        List<ResponseCodeStats> codes = List.of(new ResponseCodeStats(200, 90), new ResponseCodeStats(404, 10));

        List<DateStats> dates = List.of(new DateStats("2015-05-17", "Sunday", 100, 100.0));

        Set<String> protocols = Set.of("HTTP/1.1", "HTTP/2.0");

        TotalStats totalStats = new TotalStats(100, sizeStats, resources, codes, dates, protocols);

        LocalDate from = LocalDate.parse("2015-05-17");
        LocalDate to = LocalDate.parse("2015-05-18");
        OutputContext context = new OutputContext(files, totalStats, from, to);

        Path outputFile = tempDir.resolve("stats.md");

        WriterService writerService = new WriterService();

        // act
        writerService.write(OutputLocalFileExtension.MARKDOWN, context, outputFile);

        // assert
        String markdown = Files.readString(outputFile, StandardCharsets.UTF_8);

        assertTrue(Files.exists(outputFile));

        assertFalse(markdown.isBlank());

        assertTrue(markdown.contains("# Nginx log statistics"));

        assertTrue(markdown.contains("## Files"));

        context.files().stream().map(LogSource::getDisplayName).forEach(p -> assertTrue(markdown.contains(p)));

        long totalRequests = context.totalNginxStats().totalRequestsCount();
        assertTrue(markdown.contains(Long.toString(totalRequests)));

        assertTrue(markdown.contains("# Resource"));

        context.totalNginxStats().resources().forEach(r -> assertTrue(markdown.contains(r.resource())));

        context.totalNginxStats()
                .responseCodes()
                .forEach(code -> assertTrue(markdown.contains(Integer.toString(code.code()))));

        context.totalNginxStats().uniqueProtocols().forEach(protocol -> assertTrue(markdown.contains(protocol)));
    }

    @Test
    @DisplayName("Сохранение статистики в формате ADOC")
    void adocTest() throws IOException {
        // assert
        Path path = Path.of("/var/log/nginx/access.log");
        LogSource logger = new LocalFileLogSource(path);
        List<LogSource> files = List.of(logger);

        ResponseSizeStats sizeStats = new ResponseSizeStats(10.0, 20, 18.0);

        List<RemoteResourceStats> resources = List.of(new RemoteResourceStats("/index.html", 100L));

        List<ResponseCodeStats> codes = List.of(new ResponseCodeStats(200, 90), new ResponseCodeStats(404, 10));

        List<DateStats> dates = List.of(new DateStats("2015-05-17", "Sunday", 100, 100.0));

        Set<String> protocols = Set.of("HTTP/1.1", "HTTP/2.0");

        TotalStats totalStats = new TotalStats(100, sizeStats, resources, codes, dates, protocols);

        LocalDate from = LocalDate.parse("2015-05-17");
        LocalDate to = LocalDate.parse("2015-05-18");
        OutputContext context = new OutputContext(files, totalStats, from, to);

        Path outputFile = tempDir.resolve("stats.ad");

        WriterService writerService = new WriterService();

        // act
        writerService.write(OutputLocalFileExtension.MARKDOWN, context, outputFile);

        // assert
        String adoc = Files.readString(outputFile, StandardCharsets.UTF_8);

        assertTrue(Files.exists(outputFile));

        assertFalse(adoc.isBlank());

        assertTrue(adoc.contains("Nginx log statistics"));

        assertTrue(adoc.contains("Files"));

        context.files().stream().map(LogSource::getDisplayName).forEach(p -> assertTrue(adoc.contains(p)));

        long totalRequests = context.totalNginxStats().totalRequestsCount();
        assertTrue(adoc.contains(Long.toString(totalRequests)));

        assertTrue(adoc.contains("Resource"));

        context.totalNginxStats().resources().forEach(r -> assertTrue(adoc.contains(r.resource())));

        context.totalNginxStats()
                .responseCodes()
                .forEach(code -> assertTrue(adoc.contains(Integer.toString(code.code()))));

        context.totalNginxStats().uniqueProtocols().forEach(protocol -> assertTrue(adoc.contains(protocol)));
    }
}
