package academy.io.input.path;

import academy.common.exceptions.LocalFileException;
import academy.common.util.FileUtils;
import academy.models.files.InputLocalFileExtension;
import academy.models.files.OutputLocalFileExtension;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.function.Predicate;

public final class LocalFilePathValidator {
    private LocalFilePathValidator() {}

    public static void validateFileForRead(Path path) {
        Objects.requireNonNull(path, "Path must not be null");

        if (!Files.exists(path)) {
            throw new LocalFileException("File does not exist: " + path);
        }
        if (!Files.isRegularFile(path)) {
            throw new LocalFileException("File is not a regular file: " + path);
        }
        if (!Files.isReadable(path)) {
            throw new LocalFileException("File is not readable: " + path);
        }
        if (hasNoValidExtensionForRead(path)) {
            throw new LocalFileException("File extension is not valid: " + path + ". Should be one of "
                    + InputLocalFileExtension.getExtensionsInString());
        }
    }

    public static void validateFileForRead(String path) {
        Objects.requireNonNull(path, "Path must not be null");
        validateFileForRead(Path.of(path));
    }

    public static void validateDirectory(Path path) {
        Objects.requireNonNull(path, "Path must not be null");
        if (!Files.exists(path)) {
            throw new LocalFileException("Directory does not exist: " + path);
        }
        if (!Files.isDirectory(path)) {
            throw new LocalFileException("Path is not a directory: " + path);
        }
    }

    public static void validateFileForWrite(Path path) {
        Objects.requireNonNull(path, "Path must not be null");

        if (hasNoValidExtensionForWrite(path)) {
            throw new LocalFileException("File extension is not valid: " + path + ". Should be one of "
                    + OutputLocalFileExtension.getExtensionsInString());
        }
        if (Files.exists(path)) {
            throw new LocalFileException("File already exists: " + path);
        }

        Path parent = path.getParent();
        if (parent == null) return;

        if (!Files.exists(parent)) {
            throw new LocalFileException("Parent directory does not exist: " + parent);
        }
        if (!Files.isDirectory(parent)) {
            throw new LocalFileException("Parent is not a directory: " + path);
        }
        if (!Files.isWritable(parent)) {
            throw new LocalFileException("Directory is not writable: " + path);
        }
    }

    public static void validateOutputFileExtension(Path outputFile, OutputLocalFileExtension outputExtension) {
        String extension = FileUtils.getFileExtension(outputFile)
                .orElseThrow(() -> new LocalFileException("File has not extension: " + outputFile));

        if (!outputExtension.matches(extension)) {
            throw new LocalFileException("Output file extension is not equal input extension: " + outputFile);
        }
    }

    private static boolean hasNoValidExtension(Path path, Predicate<String> isExtensionAllowed) {
        return FileUtils.getFileExtension(path).filter(isExtensionAllowed).isEmpty();
    }

    private static boolean hasNoValidExtensionForRead(Path path) {
        return hasNoValidExtension(path, InputLocalFileExtension::contains);
    }

    private static boolean hasNoValidExtensionForWrite(Path path) {
        return hasNoValidExtension(path, OutputLocalFileExtension::contains);
    }
}
