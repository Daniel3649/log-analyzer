package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import academy.logsource.sources.FileLogSource;
import academy.logsource.sources.LogSource;
import academy.nginx.statistics.models.DateStats;
import academy.nginx.statistics.models.ResourceStats;
import academy.nginx.statistics.models.ResponseCodeStats;
import academy.nginx.statistics.models.ResponseSizeStats;
import academy.nginx.statistics.models.TotalNginxStats;
import academy.output.OutputContext;
import academy.output.OutputFileExtension;
import academy.output.json.JsonNginxReport;
import academy.output.service.WriterService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;

public class StatsReportTest {
    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Сохранение статистики в формате JSON")
    void jsonTest() throws IOException {
        // assert
        Path path = Paths.get("/var/log/nginx/access.log");
        LogSource logger = new FileLogSource(path);
        List<LogSource> files = List.of(logger);

        ResponseSizeStats sizeStats = new ResponseSizeStats(10.0, 20, 18.0);

        List<ResourceStats> resources = List.of(
            new ResourceStats("/index.html", 100L)
        );

        List<ResponseCodeStats> codes = List.of(
            new ResponseCodeStats(200, 90),
            new ResponseCodeStats(404, 10)
        );

        List<DateStats> dates = List.of(
            new DateStats("2015-05-17", "Sunday", 100, 100.0)
        );

        List<String> protocols = List.of("HTTP/1.1", "HTTP/2.0");

        TotalNginxStats totalStats = new TotalNginxStats(
            100,
            sizeStats,
            resources,
            codes,
            dates,
            protocols
        );

        LocalDate from = LocalDate.parse("2015-05-17");
        LocalDate to = LocalDate.parse("2015-05-18");
        OutputContext context = new OutputContext(files, totalStats, from, to);

        Path outputFile = tempDir.resolve("stats.json");

        WriterService writerService = new WriterService();

        //act
        writerService.write(OutputFileExtension.JSON, context, outputFile);

        //assert
        String json = Files.readString(outputFile, StandardCharsets.UTF_8);
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        JsonNginxReport report = mapper.readValue(json, JsonNginxReport.class);

        assertTrue(Files.exists(outputFile));

        assertFalse(json.isBlank());

        assertEquals(
            context.totalNginxStats().totalRequestsCount(),
            report.totalRequestsCount()
        );
        assertEquals(
            context.totalNginxStats().responseSizeInBytes(),
            report.responseSizeInBytes()
        );
        assertEquals(
            context.totalNginxStats().resources(),
            report.resources()
        );
        assertEquals(
            context.totalNginxStats().responseCodes(),
            report.responseCodes()
        );
        assertEquals(
            context.totalNginxStats().requestsPerDate(),
            report.requestsPerDate()
        );
        assertEquals(
            context.totalNginxStats().uniqueProtocols(),
            report.uniqueProtocols()
        );

        List<String> expectedFiles = context.files().stream()
            .map(LogSource::getPath)
            .toList();

        assertEquals(expectedFiles, report.files());

    }

    @Test
    @DisplayName("Сохранение статистики в формате MARKDOWN")
    void markdownTest() throws IOException {
        // assert
        Path path = Paths.get("/var/log/nginx/access.log");
        LogSource logger = new FileLogSource(path);
        List<LogSource> files = List.of(logger);

        ResponseSizeStats sizeStats = new ResponseSizeStats(10.0, 20, 18.0);

        List<ResourceStats> resources = List.of(
            new ResourceStats("/index.html", 100L)
        );

        List<ResponseCodeStats> codes = List.of(
            new ResponseCodeStats(200, 90),
            new ResponseCodeStats(404, 10)
        );

        List<DateStats> dates = List.of(
            new DateStats("2015-05-17", "Sunday", 100, 100.0)
        );

        List<String> protocols = List.of("HTTP/1.1", "HTTP/2.0");

        TotalNginxStats totalStats = new TotalNginxStats(
            100,
            sizeStats,
            resources,
            codes,
            dates,
            protocols
        );

        LocalDate from = LocalDate.parse("2015-05-17");
        LocalDate to = LocalDate.parse("2015-05-18");
        OutputContext context = new OutputContext(files, totalStats, from, to);

        Path outputFile = tempDir.resolve("stats.md");

        WriterService writerService = new WriterService();

        //act
        writerService.write(OutputFileExtension.MARKDOWN, context, outputFile);

        //assert
        String markdown = Files.readString(outputFile, StandardCharsets.UTF_8);

        assertTrue(Files.exists(outputFile));

        assertFalse(markdown.isBlank());

        assertTrue(markdown.contains("# Nginx log statistics"));

        assertTrue(markdown.contains("## Files"));

        context.files().stream()
            .map(LogSource::getPath)
            .forEach(p ->
                assertTrue(markdown.contains(p)));

        long totalRequests = context.totalNginxStats().totalRequestsCount();
        assertTrue(markdown.contains(Long.toString(totalRequests)));

        assertTrue(
            markdown.contains("# Resource"));

        context.totalNginxStats().resources().forEach(r ->
            assertTrue(markdown.contains(r.resource())));

        context.totalNginxStats().responseCodes().forEach(code ->
            assertTrue(markdown.contains(Integer.toString(code.code()))));

        context.totalNginxStats().uniqueProtocols().forEach(protocol ->
            assertTrue(markdown.contains(protocol)));
    }

    @Test
    @DisplayName("Сохранение статистики в формате ADOC")
    void adocTest() throws IOException {
        // assert
        Path path = Paths.get("/var/log/nginx/access.log");
        LogSource logger = new FileLogSource(path);
        List<LogSource> files = List.of(logger);

        ResponseSizeStats sizeStats = new ResponseSizeStats(10.0, 20, 18.0);

        List<ResourceStats> resources = List.of(
            new ResourceStats("/index.html", 100L)
        );

        List<ResponseCodeStats> codes = List.of(
            new ResponseCodeStats(200, 90),
            new ResponseCodeStats(404, 10)
        );

        List<DateStats> dates = List.of(
            new DateStats("2015-05-17", "Sunday", 100, 100.0)
        );

        List<String> protocols = List.of("HTTP/1.1", "HTTP/2.0");

        TotalNginxStats totalStats = new TotalNginxStats(
            100,
            sizeStats,
            resources,
            codes,
            dates,
            protocols
        );

        LocalDate from = LocalDate.parse("2015-05-17");
        LocalDate to = LocalDate.parse("2015-05-18");
        OutputContext context = new OutputContext(files, totalStats, from, to);

        Path outputFile = tempDir.resolve("stats.adoc");

        WriterService writerService = new WriterService();

        //act
        writerService.write(OutputFileExtension.MARKDOWN, context, outputFile);

        //assert
        String adoc = Files.readString(outputFile, StandardCharsets.UTF_8);

        assertTrue(Files.exists(outputFile));

        assertFalse(adoc.isBlank());

        assertTrue(adoc.contains("Nginx log statistics"));

        assertTrue(adoc.contains("Files"));

        context.files().stream()
            .map(LogSource::getPath)
            .forEach(p ->
                assertTrue(adoc.contains(p)));

        long totalRequests = context.totalNginxStats().totalRequestsCount();
        assertTrue(adoc.contains(Long.toString(totalRequests)));

        assertTrue(
            adoc.contains("Resource"));

        context.totalNginxStats().resources().forEach(r ->
            assertTrue(adoc.contains(r.resource())));

        context.totalNginxStats().responseCodes().forEach(code ->
            assertTrue(adoc.contains(Integer.toString(code.code()))));

        context.totalNginxStats().uniqueProtocols().forEach(protocol ->
            assertTrue(adoc.contains(protocol)));
    }
}
