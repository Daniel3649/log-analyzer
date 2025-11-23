package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.Application;
import academy.common.exceptions.DateException;
import academy.common.exceptions.LocalFileException;
import academy.common.exceptions.RemoteFileException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;
import picocli.CommandLine.ParameterException;

public class ArgumentValidationTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("На вход передан несуществующий локальный файл")
    void test1() {
        // assert
        Path logFile = tempDir.resolve("access.log");
        Path outputFile = tempDir.resolve("output.json");

        String[] args = {
            "--path", logFile.toString(),
            "--format", "JSON",
            "--output", outputFile.toString()
        };

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        cmd.setCaseInsensitiveEnumValuesAllowed(true);

        assertThrows(LocalFileException.class, () -> {
            cmd.parseArgs(args);
            app.run();
        });
    }

    @Test
    @DisplayName("На вход передан несуществующий удаленный файл")
    void test2() {
        String noExistingURI = "https://raw.githubusercontent.com/elastic/examples/"
                + "master/Common%20Data%20Formats/nginx_logs/nginx_log"; // если добавить в конец s, то ссылка валидная
        Path outputFile = tempDir.resolve("output.json");

        String[] args = {"--path", noExistingURI, "--format", "JSON", "--output", outputFile.toString()};

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        cmd.setCaseInsensitiveEnumValuesAllowed(true);

        assertThrows(RemoteFileException.class, () -> {
            cmd.parseArgs(args);
            app.run();
        });
    }

    @ParameterizedTest
    @ValueSource(strings = ".docx")
    @DisplayName("На вход передан файл в неподдерживаемом формате")
    void test3(String extension) throws IOException {
        String fileNameWithUnsupportedExtension = "logs" + extension;
        Path path = tempDir.resolve(fileNameWithUnsupportedExtension);
        Files.createFile(path);

        Path outputFile = tempDir.resolve("output.json");

        String[] args = {
            "--path", path.toString(),
            "--format", "JSON",
            "--output", outputFile.toString()
        };

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        cmd.setCaseInsensitiveEnumValuesAllowed(true);

        assertThrows(LocalFileException.class, () -> {
            cmd.parseArgs(args);
            app.run();
        });
    }

    @ParameterizedTest
    @EmptySource
    @ValueSource(strings = {"2025.01.01 10:30", "today"})
    @DisplayName("На вход переданы невалидные параметры --from / --to - {0}")
    void test4(String from) throws IOException {
        Path logFile = tempDir.resolve("access.log");
        Files.createFile(logFile);
        Path outputFile = tempDir.resolve("output.json");

        String[] args = {
            "--path", logFile.toString(), "--format", "JSON", "--from", from, "--output", outputFile.toString()
        };

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        cmd.setCaseInsensitiveEnumValuesAllowed(true);

        assertThrows(ParameterException.class, () -> {
            cmd.parseArgs(args);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = "txt")
    @DisplayName("Результаты запрошены в неподдерживаемом формате {0}")
    void test5(String format) throws IOException {
        Path logFile = tempDir.resolve("access.log");
        Files.createFile(logFile);
        Path outputFile = tempDir.resolve("result.json");

        String[] args = {
            "--path", logFile.toString(),
            "--format", format,
            "--output", outputFile.toString()
        };

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        cmd.setCaseInsensitiveEnumValuesAllowed(true);

        assertThrows(ParameterException.class, () -> {
            cmd.parseArgs(args);
        });
    }

    @ParameterizedTest
    @MethodSource("test6ArgumentsSource")
    @DisplayName("По пути в аргументе --output указан файл с некорректным расширением")
    void test6(String format, String output) throws IOException {
        Path logFile = tempDir.resolve("access.log");
        Files.createFile(logFile);
        Path outputFile = tempDir.resolve(output);

        String[] args = {
            "--path", logFile.toString(),
            "--format", format,
            "--output", outputFile.toString()
        };

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        cmd.setCaseInsensitiveEnumValuesAllowed(true);

        Exception ex = assertThrows(Exception.class, () -> {
            cmd.parseArgs(args);
            app.run();
        });

        assertTrue(
                ex instanceof LocalFileException || ex instanceof ParameterException,
                () -> "Unexpected exception type: " + ex);
    }

    @Test
    @DisplayName("По пути в аргументе --output уже существует файл")
    void test7() throws IOException {
        String outputFileName = "existedFile.json";
        Path outputPath = tempDir.resolve(outputFileName);
        Files.createFile(outputPath);

        Path logFile = tempDir.resolve("access.log");
        Files.createFile(logFile);

        String[] args = {
            "--path", logFile.toString(),
            "--format", "JSON",
            "--output", outputPath.toString()
        };

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        cmd.setCaseInsensitiveEnumValuesAllowed(true);

        assertThrows(ParameterException.class, () -> {
            cmd.parseArgs(args);
            app.run();
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"--path", "--output", "--format", "-p", "-o", "-f"})
    @DisplayName("На вход не передан обязательный параметр \"{0}\"")
    void test8(String argument) {
        String validPath = "scripts/data/access.log";
        String validOutput = "result.json";
        String validFormat = "json";

        String[] args;
        switch (argument) {
            case "--path", "-p" -> args = new String[] {"--output", validOutput, "--format", validFormat};
            case "--output", "-o" -> args = new String[] {"--path", validPath, "--format", validFormat};
            case "--format", "-f" -> args = new String[] {"--path", validPath, "--output", validOutput};
            default -> throw new IllegalStateException("Unexpected argument: " + argument);
        }

        CommandLine cmd = new CommandLine(new Application());

        assertThrows(ParameterException.class, () -> cmd.parseArgs(args));
    }

    @ParameterizedTest
    @ValueSource(strings = {"--input", "--filter"})
    @DisplayName("На вход передан неподдерживаемый параметр \"{0}\"")
    void test9(String argument) throws IOException {
        Path outputPath = tempDir.resolve("result.json");
        Path logFile = tempDir.resolve("access.log");
        Files.createFile(logFile);

        String[] args = {
            argument, "1", "--path", logFile.toString(), "--format", "JSON", "--output", outputPath.toString()
        };

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        cmd.setCaseInsensitiveEnumValuesAllowed(true);

        assertThrows(ParameterException.class, () -> {
            cmd.parseArgs(args);
        });
    }

    @Test
    @DisplayName("Значение параметра --from больше, чем значение параметра --to")
    void test10() throws IOException {
        Path outputPath = tempDir.resolve("result.json");
        Path logFile = tempDir.resolve("access.log");
        Files.createFile(logFile);

        String[] args = {
            "--path", logFile.toString(),
            "--format", "JSON",
            "--from", "2015-05-17",
            "--to", "2015-05-16",
            "--output", outputPath.toString()
        };

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        cmd.setCaseInsensitiveEnumValuesAllowed(true);

        assertThrows(DateException.class, () -> {
            cmd.parseArgs(args);
            app.run();
        });
    }

    private static Stream<Arguments> test6ArgumentsSource() {
        return Stream.of(
                Arguments.of("markdown", "./results.txt"),
                Arguments.of("json", "./results.md"),
                Arguments.of("adoc", "./results.ad1"));
    }
}
