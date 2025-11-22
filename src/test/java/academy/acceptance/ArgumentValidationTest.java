package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.stream.Stream;
import academy.Application;
import academy.exceptions.DateException;
import academy.validators.DateValidator;
import org.junit.jupiter.params.provider.EmptySource;
import picocli.CommandLine;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine.ParameterException;

public class ArgumentValidationTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("На вход передан несуществующий локальный файл")
    void test1() throws IOException {
        String noExistingFileName = "noExisting.log";
        Path path = tempDir.resolve(noExistingFileName);

        Application cmdObj = new Application();
        CommandLine cmd = new CommandLine(cmdObj);

        assertThrows(
            ParameterException.class,
            () -> cmd.parseArgs("--path", path.toString())
        );
    }

    @Test
    @DisplayName("На вход передан несуществующий удаленный файл")
    void test2() {
        String noExistingURI = "https://raw.githubusercontent.com/elastic/examples/" +
            "master/Common%20Data%20Formats/nginx_logs/nginx_log"; // если добавить в конец s, то ссылка валидная

        Application cmdObj = new Application();
        CommandLine cmd = new CommandLine(cmdObj);

        assertThrows(
            ParameterException.class,
            () -> cmd.parseArgs("--path", noExistingURI)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = ".docx")
    @DisplayName("На вход передан файл в неподдерживаемом формате")
    void test3(String extension) throws IOException {
        String fileNameWithUnsupportedExtension = "logs" + extension;
        Path path = tempDir.resolve(fileNameWithUnsupportedExtension);
        Files.createFile(path);

        Application cmdObj = new Application();
        CommandLine cmd = new CommandLine(cmdObj);

        assertThrows(
            ParameterException.class,
            () -> cmd.parseArgs("--path", path.toString())
        );
    }

    @ParameterizedTest
    @EmptySource
    @ValueSource(strings = {"2025.01.01 10:30", "today"})
    @DisplayName("На вход переданы невалидные параметры --from / --to - {0}")
    void test4(String from) {
        Application cmdObj = new Application();
        CommandLine cmd = new CommandLine(cmdObj);

        assertThrows(
            ParameterException.class,
            () -> cmd.parseArgs("--from", from)
        );

        assertThrows(
            ParameterException.class,
            () -> cmd.parseArgs("--to", from)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = "txt")
    @DisplayName("Результаты запрошены в неподдерживаемом формате {0}")
    void test5(String format) {
        Application cmdObj = new Application();
        CommandLine cmd = new CommandLine(cmdObj);

        assertThrows(
            ParameterException.class,
            () -> cmd.parseArgs("--format", format)
        );
    }

    @ParameterizedTest
    @MethodSource("test6ArgumentsSource")
    @DisplayName("По пути в аргументе --output указан файл с некорректным расширением")
    void test6(String format, String output) {
        Path path = tempDir.resolve(output);

        Application cmdObj = new Application();
        CommandLine cmd = new CommandLine(cmdObj);

        assertThrows(
            ParameterException.class,
            () -> cmd.parseArgs("--output", path.toString())
        );
    }

    @Test
    @DisplayName("По пути в аргументе --output уже существует файл")
    void test7() throws IOException {
        String fileName = "existedFile.json";
        Path path = tempDir.resolve(fileName);
        Files.createFile(path);

        Application cmdObj = new Application();
        CommandLine cmd = new CommandLine(cmdObj);

        assertThrows(
            ParameterException.class,
            () -> cmd.parseArgs("--output", path.toString())
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"--path", "--output", "--format", "-p", "-o", "-f"})
    @DisplayName("На вход не передан обязательный параметр \"{0}\"")
    void test8(String argument) {
        Application cmdObj = new Application();
        CommandLine cmd = new CommandLine(cmdObj);

        assertThrows(
            ParameterException.class,
            () -> cmd.parseArgs(argument) // не передается значение параметра argument
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"--input", "--filter"})
    @DisplayName("На вход передан неподдерживаемый параметр \"{0}\"")
    void test9(String argument) {
        Application cmdObj = new Application();
        CommandLine cmd = new CommandLine(cmdObj);

        assertThrows(
            ParameterException.class,
            () -> cmd.parseArgs(argument, "1")
        );
    }

    @Test
    @DisplayName("Значение параметра --from больше, чем значение параметра --to")
    void test10() throws IOException {
        LocalDate fromDate = LocalDate.parse("2025-01-01", DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate toDate = LocalDate.parse("2024-01-01", DateTimeFormatter.ISO_LOCAL_DATE);

        assertThrows(DateException.class, () -> DateValidator.validateDateRange(fromDate, toDate));
    }

    private static Stream<Arguments> test6ArgumentsSource() {
        return Stream.of(
                Arguments.of("markdown", "./results.txt"),
                Arguments.of("json", "./results.md"),
                Arguments.of("adoc", "./results.ad1"));
    }
}
