package academy.logsource.sources;

import academy.validators.FilePathValidator;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.stream.Stream;

public final class FileLogSource implements LogSource {
    private final Path path;

    public FileLogSource(Path path) {
        this.path = path;
    }

    public FileLogSource(String path) {
        this.path = Paths.get(path);
    }

    @Override
    public String getPath() {
        return path.getFileName().toString();
    }

    @Override
    public Stream<String> lines() throws IOException {
        FilePathValidator.validateFileForRead(path);
        return Files.lines(path, StandardCharsets.UTF_8);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || o.getClass() != FileLogSource.class) return false;

        FileLogSource other = (FileLogSource) o;
        return path.equals(other.path);
    }

    @Override
    public int hashCode() {
        return Objects.hash(path);
    }

    @Override
    public String toString() {
        return path.toString();
    }
}
