package academy.logsource.parser;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import academy.common.exceptions.LocalFileException;
import academy.common.exceptions.RemoteFileException;
import academy.http.HttpCaller;
import academy.http.HttpCallersFactory;
import academy.io.input.source.LocalFileLogSource;
import academy.io.input.source.LogSource;
import academy.io.input.source.LogSourceParser;
import academy.io.input.source.RemoteFileLogSource;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class LogSourceParserTest {
    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Создание списка объектов LogSource на основе локальных путей файлов")
    void parse_givenLocalPlainFilePaths_returnLogSourceList() throws IOException {
        // arrange
        Path firstFile = tempDir.resolve("first.txt");
        Path secondFile = tempDir.resolve("second.log");
        List<String> paths = List.of(firstFile.toString(), secondFile.toString());
        Files.createFile(firstFile);
        Files.createFile(secondFile);

        LogSource firstLogSource = new LocalFileLogSource(firstFile);
        LogSource secondLogSource = new LocalFileLogSource(secondFile);
        List<LogSource> expectedLogSources = List.of(firstLogSource, secondLogSource);

        LogSourceParser logSourceParser = new LogSourceParser();

        // act
        List<LogSource> actualLogSources = logSourceParser.parse(paths);

        // assert
        assertThat(actualLogSources).isEqualTo(expectedLogSources);
    }

    @Test
    @DisplayName("Создание списка из объекта LogSource на основе uri удаленного файла")
    void parse_givenURI_returnLogSourceList() throws IOException {
        // arrange
        String uri =
                "https://raw.githubusercontent.com/elastic/examples/master/Common%20Data%20Formats/nginx_logs/nginx_logs";
        List<String> paths = List.of(uri);

        HttpCaller<InputStream> caller = HttpCallersFactory.getInputStream();
        LogSource logSource = new RemoteFileLogSource(URI.create(uri), caller);
        List<LogSource> expectedLogSources = List.of(logSource);

        LogSourceParser logSourceParser = new LogSourceParser();

        // act
        List<LogSource> actualLogSources = logSourceParser.parse(paths);

        // assert
        assertThat(actualLogSources).isEqualTo(expectedLogSources);
    }

    @Test
    @DisplayName("Создание списка из объекта LogSource на основе путей локальных файлов с glob шаблонами")
    void parse_givenGlobFilePatterns_returnLogSourceList() throws IOException {
        // arrange
        Path firstFile = tempDir.resolve("first.txt");
        Path secondFile = tempDir.resolve("second.log");
        Path thirdFile = tempDir.resolve("third.doc");
        Files.createFile(firstFile);
        Files.createFile(secondFile);
        Files.createFile(thirdFile);

        Path directoryPath = tempDir.resolve("directory");
        Files.createDirectory(directoryPath);
        Path fourthFle = tempDir.resolve("directory/fourth.log");
        Path fifthFile = tempDir.resolve("directory/fifth.log");
        Files.createFile(fourthFle);
        Files.createFile(fifthFile);

        String firstGlobPattern = tempDir.resolve("direct?ry/f*rth.log").toString();
        String secondGlobPattern = tempDir.resolve("[!s][a-z]*.*").toString();
        List<String> paths = List.of(firstGlobPattern, secondGlobPattern);

        LogSource firstLogSource = new LocalFileLogSource(firstFile);
        LogSource secondLogSource = new LocalFileLogSource(fourthFle);
        List<LogSource> expectedLogSources = List.of(secondLogSource, firstLogSource);

        LogSourceParser logSourceParser = new LogSourceParser();

        // act
        List<LogSource> actualLogSources = logSourceParser.parse(paths);

        // assert
        assertThat(actualLogSources).isEqualTo(expectedLogSources);
    }

    @Test
    @DisplayName("Передача пути несуществующего локального файла")
    void parse_givenNotExistedLocalFilePath_throwException() {
        Path notExistedPath = tempDir.resolve("not_existed.txt");

        List<String> paths = List.of(notExistedPath.toString());
        LogSourceParser logSourceParser = new LogSourceParser();

        assertThrows(LocalFileException.class, () -> logSourceParser.parse(paths));
    }

    @Test
    @DisplayName("Передача URI несуществующего удаленного файла")
    void parse_givenNotExistedRemoteFileURI_throwException() {
        String noExistingURI = "https://raw.githubusercontent.com/elastic/examples/"
                + "master/Common%20Data%20Formats/nginx_logs/nginx_log"; // если добавить в конец s, то ссылка валидная

        List<String> paths = List.of(noExistingURI);
        LogSourceParser logSourceParser = new LogSourceParser();

        assertThrows(RemoteFileException.class, () -> logSourceParser.parse(paths));
    }

    @Test
    @DisplayName("Передача пути локального файла с некорректным расширением")
    void parse_givenLocalFileWithIncorrectExtension_throwException() throws IOException {
        Path path = tempDir.resolve("incorrect_extension.doc");
        Files.createFile(path);

        List<String> paths = List.of(path.toString());
        LogSourceParser logSourceParser = new LogSourceParser();

        assertThrows(LocalFileException.class, () -> logSourceParser.parse(paths));
    }

    @Test
    @DisplayName("Передача файлового пути некорректного формата")
    void parse_givenIncorrectPath_throwException() {
        Path incorrectPath = tempDir.resolve("n&ot_existed.txt");

        List<String> paths = List.of(incorrectPath.toString());
        LogSourceParser logSourceParser = new LogSourceParser();

        assertThrows(LocalFileException.class, () -> logSourceParser.parse(paths));
    }
}
