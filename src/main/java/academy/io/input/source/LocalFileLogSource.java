package academy.io.input.source;

import academy.io.input.path.FilePathValidator;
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

    public LocalFileLogSource(String path) {
        this.path = Path.of(path);
    }

    @Override
    public String getPath() {
        if (path == null) {
            throw new IllegalStateException("path must not be null");
        }

        Path fileName = path.getFileName();
        return fileName != null ? fileName.toString() : path.toString();
    }

    @Override
    public Stream<String> lines() throws IOException {
        FilePathValidator.validateFileForRead(path);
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
