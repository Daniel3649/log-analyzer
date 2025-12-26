package academy.io.input.path;

import academy.models.files.FileType;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

public final class FileClassifier {
    private static final Set<Character> GLOB_CHARS = Set.of('*', '?', '[', ']');

    private static final Pattern HTTP_URL = Pattern.compile("(?i)^https?://.+");

    private FileClassifier() {}

    public static FileType detectType(String path) {
        Objects.requireNonNull(path, "path must not be null");
        if (path.isEmpty()) {
            throw new IllegalArgumentException("path must not be empty");
        }

        String trimmedPath = path.trim();
        if (isHttpUrl(trimmedPath)) {
            return FileType.REMOTE_FILE;
        }
        if (containsGlobChars(trimmedPath)) {
            return FileType.LOCAL_GLOB;
        }

        return FileType.LOCAL_FILE;
    }

    private static boolean isHttpUrl(String path) {
        return path != null && HTTP_URL.matcher(path).matches();
    }

    public static boolean containsGlobChars(String path) {
        Objects.requireNonNull(path, "path must not be null");

        for (int i = 0; i <= path.length() - 1; i++) {
            if (GLOB_CHARS.contains(path.charAt(i))) {
                return true;
            }
        }
        return false;
    }
}
