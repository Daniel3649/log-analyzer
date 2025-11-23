package academy.io.input.path;

import academy.common.exceptions.LocalFileException;
import academy.common.util.FileUtils;
import academy.models.files.InputLocalFileExtension;
import academy.models.files.OutputLocalFileExtension;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public final class FilePathValidator {
    private FilePathValidator() {}

    public static void validateFileForRead(Path path) {
        if (path == null) {
            throw new IllegalArgumentException("Path must not be null");
        }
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

    public static void validateDirectory(Path path) {
        if (path == null) {
            throw new IllegalArgumentException("Path must not be null");
        }
        if (!Files.exists(path)) {
            throw new LocalFileException("Directory does not exist: " + path);
        }
        if (!Files.isDirectory(path)) {
            throw new LocalFileException("File does not directory: " + path);
        }
    }

    public static void validateFileForWrite(Path path) {
        if (path == null) {
            throw new IllegalArgumentException("Path must not be null");
        }
        if (hasNoValidExtensionForWrite(path)) {
            throw new LocalFileException("File extension is not valid: " + path + ". Should be one of "
                    + OutputLocalFileExtension.getExtensionsInString());
        }
        if (Files.exists(path)) {
            throw new LocalFileException("File already exists: " + path);
        }

        Path parent = path.getParent();
        if (parent == null) return;

        if (!Files.isDirectory(parent)) {
            throw new LocalFileException("Parent is not a directory: " + path);
        }
        if (!Files.isWritable(parent)) {
            throw new LocalFileException("Directory is not readable: " + path);
        }
    }

    private static boolean hasNoValidExtensionForRead(Path path) {
        Optional<String> extension = FileUtils.getFileExtension(path);
        return extension.filter(InputLocalFileExtension::contains).isEmpty();
    }

    private static boolean hasNoValidExtensionForWrite(Path path) {
        Optional<String> extension = FileUtils.getFileExtension(path);
        return extension.filter(OutputLocalFileExtension::contains).isEmpty();
    }

    public static void validateFileForRead(String path) {
        validateFileForRead(Path.of(path));
    }
}
