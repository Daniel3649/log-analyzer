package academy.io.input.path;

import academy.models.files.FileType;
import java.util.Objects;
import java.util.Set;

public final class FileClassifier {
    private static final Set<Character> GLOB_CHARS = Set.of('*', '?', '[', ']');

    private static final String SCHEME_SEPARATOR = "://";
    private static final String HTTP_SCHEME = "http";
    private static final String HTTPS_SCHEME = "https";
    private static final int FIRST_INDEX = 0;

    private FileClassifier() {}

    public static FileType detectType(String path) {
        Objects.requireNonNull(path, "path must not be null");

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
        int schemeSeparatorInd = path.indexOf(SCHEME_SEPARATOR);
        if (schemeSeparatorInd <= FIRST_INDEX) {
            return false;
        }

        String scheme = path.substring(FIRST_INDEX, schemeSeparatorInd).toLowerCase();
        return scheme.equals(HTTP_SCHEME) || scheme.equals(HTTPS_SCHEME);
    }

    public static boolean containsGlobChars(String path) {
        Objects.requireNonNull(path, "path must not be null");

        for (char c : path.toCharArray()) {
            if (GLOB_CHARS.contains(c)) {
                return true;
            }
        }
        return false;
    }
}
