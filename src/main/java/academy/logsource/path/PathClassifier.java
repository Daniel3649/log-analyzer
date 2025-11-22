package academy.logsource.path;

import java.util.regex.Pattern;

public final class PathClassifier {
    private static final Pattern HTTP_URL = Pattern.compile("(?i)^https?://.+$");
    private static final Pattern UNIX_PLAIN_PATH =
            Pattern.compile("^(?![a-zA-Z][a-zA-Z0-9+.-]*://)" + "/?(?:[^/\\r\\n*?\\[\\]]+/)*[^/\\r\\n*?\\[\\]]+$");
    private static final Pattern WINDOWS_PLAIN_PATH = Pattern.compile("^(?![a-zA-Z][a-zA-Z0-9+.-]*://)"
            + "(?:[A-Za-z]:)?[\\\\/]?(?:[^\\\\/:*?\\[\\]\\r\\n]+[\\\\/])*[^\\\\/:*?\\[\\]\\r\\n]+$");
    private static final Pattern UNIX_GLOB_PATH =
            Pattern.compile("^(?![a-zA-Z][a-zA-Z0-9+.-]*://)/?(?:[^/\\r\\n]+/)*[^/\\r\\n]+$");
    private static final Pattern WINDOWS_GLOB_PATH =
            Pattern.compile("^(?![a-zA-Z][a-zA-Z0-9+.-]*://)(?:[A-Za-z]:)?[\\\\/]?(?:[^\\\\/<>:\"|\\r\\n]+[\\\\/])*"
                    + "[^\\\\/<>:\"|\\r\\n]+$");
    private static final int INDEX_NOT_FOUND = -1;
    private static final char GLOB_ASTERISK = '*';
    private static final char GLOB_QUESTION_MARK = '?';
    private static final char GLOB_CLASS_OPEN = '[';
    private static final char GLOB_CLASS_CLOSE = ']';

    private PathClassifier() {}

    public static PathType detectType(String path) {
        if (path == null || path.isBlank()) {
            return PathType.UNKNOWN;
        }

        if (isHttpUrl(path)) {
            return PathType.HTTP_URL;
        }
        if (isPlainPath(path)) {
            return PathType.LOCAL_FILE;
        }
        if (isGlobPlainPath(path)) {
            return PathType.LOCAL_GLOB;
        }
        return PathType.UNKNOWN;
    }

    private static boolean isHttpUrl(String path) {
        return HTTP_URL.matcher(path).matches();
    }

    private static boolean isPlainPath(String path) {
        return UNIX_PLAIN_PATH.matcher(path).matches()
                || WINDOWS_PLAIN_PATH.matcher(path).matches();
    }

    private static boolean isGlobPlainPath(String path) {
        if (path == null || path.isBlank()) {
            return false;
        }

        boolean matchesOsPath = UNIX_GLOB_PATH.matcher(path).matches()
                || WINDOWS_GLOB_PATH.matcher(path).matches();

        return matchesOsPath && containsGlobMeta(path);
    }

    public static boolean containsGlobMeta(String s) {
        return containsChar(s, GLOB_ASTERISK) || containsChar(s, GLOB_QUESTION_MARK) || containsCharacterClass(s);
    }

    private static boolean containsChar(String s, char ch) {
        return s.indexOf(ch) != INDEX_NOT_FOUND;
    }

    private static boolean containsCharacterClass(String s) {
        int open = s.indexOf(GLOB_CLASS_OPEN);
        int close = s.indexOf(GLOB_CLASS_CLOSE, open + 1);
        return open != INDEX_NOT_FOUND && close > open;
    }
}
