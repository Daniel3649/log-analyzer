package academy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

        int exitCode = new CommandLine(new Application()).execute(args);

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputFile));
        assertTrue(Files.size(outputFile) > 0);
    }
}
