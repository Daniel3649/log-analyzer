package academy.common.util;

import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

public final class FileUtils {
    private static final int INDEX_NOT_FOUND = -1;

    private FileUtils() {}

    public static Optional<String> getFileExtension(Path path) {
        Objects.requireNonNull(path, "path must not be null");

        Path fileNamePath = path.getFileName();
        if (fileNamePath == null) {
            return Optional.empty();
        }

        String fileName = fileNamePath.toString();
        int lastDotIndex = fileName.lastIndexOf('.');

        if (hasNoExtension(fileName, lastDotIndex)) {
            return Optional.empty();
        }

        String extension = fileName.substring(lastDotIndex + 1);
        if (extension.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(extension);
    }

    private static boolean hasNoExtension(String fileName, int lastDotIndex) {
        return lastDotIndex == INDEX_NOT_FOUND || isSingleLeadingDot(fileName, lastDotIndex);
    }

    private static boolean isSingleLeadingDot(String fileName, int lastDotIndex) {
        boolean dotIsFirstChar = lastDotIndex == 0;
        boolean noMoreDotsAfterFirst = fileName.indexOf('.', 1) == INDEX_NOT_FOUND;
        return dotIsFirstChar && noMoreDotsAfterFirst;
    }
}
