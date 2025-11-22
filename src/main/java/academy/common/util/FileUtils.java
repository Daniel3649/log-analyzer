package academy.common.util;

import java.nio.file.Path;
import java.util.Optional;

public final class FileUtils {
    private static final int INDEX_NOT_FOUND = -1;
    private static final int FIRST_CHAR_INDEX = 0;
    private static final int SECOND_CHAR_INDEX = 1;

    private FileUtils() {}

    public static Optional<String> getFileExtension(Path path) {
        if (path == null) {
            return Optional.empty();
        }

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
        if (lastDotIndex == INDEX_NOT_FOUND) {
            return true;
        }
        return isSingleLeadingDot(fileName, lastDotIndex);
    }

    private static boolean isSingleLeadingDot(String fileName, int lastDotIndex) {
        boolean dotIsFirstChar = lastDotIndex == FIRST_CHAR_INDEX;
        boolean noMoreDotsAfterFirst = fileName.indexOf('.', SECOND_CHAR_INDEX) == INDEX_NOT_FOUND;
        return dotIsFirstChar && noMoreDotsAfterFirst;
    }
}
