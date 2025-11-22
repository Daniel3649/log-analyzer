package academy.io.input.path;

import academy.models.files.FileType;
import java.util.Objects;
import java.util.Set;

public final class FileClassifier {
    private static final Set<Character> GLOB_CHARS = Set.of('*', '?', '[', ']');

    private FileClassifier() {}

    public static FileType detectType(String rawPath) {
        Objects.requireNonNull(rawPath, "path must not be null");
        String path = rawPath.trim();

        if (isHttpUrl(path)) {
            return FileType.REMOTE_FILE;
        }
        if (containsGlobChars(path)) {
            return FileType.LOCAL_GLOB;
        }

        return FileType.LOCAL_FILE;
    }

    private static boolean isHttpUrl(String path) {
        int schemeSep = path.indexOf("://");
        if (schemeSep <= 0) {
            return false;
        }
        String scheme = path.substring(0, schemeSep).toLowerCase();
        return scheme.equals("http") || scheme.equals("https");
    }

    public static boolean containsGlobChars(String path) {
        for (char c : path.toCharArray()) {
            if (GLOB_CHARS.contains(c)) {
                return true;
            }
        }
        return false;
    }
}
