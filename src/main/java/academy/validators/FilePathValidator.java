package academy.validators;

import academy.exceptions.FileFormatException;
import academy.file.FileUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.Set;

public final class FilePathValidator {
    private static final Set<String> ALLOWED_FILE_EXTENSIONS = Set.of("txt", "log");

    private FilePathValidator() {}

    public static void validateFileForRead(Path path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException("Path must not be null");
        }
        if (!Files.exists(path)) {
            throw new IOException("File does not exist: " + path);
        }
        if (!Files.isRegularFile(path)) {
            throw new IOException("File is not a regular file: " + path);
        }
        if (!Files.isReadable(path)) {
            throw new IOException("File is not readable: " + path);
        }
        if (!hasValidExtension(path)) {
            throw new FileFormatException("File extension is not valid: " + path + ". Should be one of " + ALLOWED_FILE_EXTENSIONS);
        }
    }

    public static void validateDirectory(Path path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException("Path must not be null");
        }
        if (!Files.exists(path)) {
            throw new IOException("Directory does not exist: " + path);
        }
        if (!Files.isDirectory(path)) {
            throw new IOException("File does not directory: " + path);
        }
    }

    private static boolean hasValidExtension(Path path) {
        Optional<String> extension = FileUtils.getFileExtension(path);
        return extension.filter(ALLOWED_FILE_EXTENSIONS::contains).isPresent();
    }

    public static void validateFileForRead(String path) throws IOException {
        validateFileForRead(Paths.get(path));
    }
}
