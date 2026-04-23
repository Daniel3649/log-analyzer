package academy.io.input.source;

import academy.io.input.path.LocalFilePathValidator;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.stream.Stream;

public final class LocalFileLogSource implements LogSource {
    private final Path path;

    public LocalFileLogSource(Path path) {
        this.path = Objects.requireNonNull(path, "path must not be null");
    }

    @Override
    public String getPath() {
        return path.toString();
    }

    @Override
    public String getDisplayName() {
        Path filename = path.getFileName();
        return Objects.requireNonNullElse(filename, path).toString();
    }

    @Override
    public Stream<String> lines() throws IOException {
        LocalFilePathValidator.validateFileForRead(path);
        return Files.lines(path, StandardCharsets.UTF_8);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || o.getClass() != LocalFileLogSource.class) return false;

        LocalFileLogSource other = (LocalFileLogSource) o;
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
