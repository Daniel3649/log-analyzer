package academy.models.files;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public enum OutputLocalFileExtension {
    JSON("json"),
    MARKDOWN("md"),
    ADOC("adoc");

    final String extension;

    OutputLocalFileExtension(String extension) {
        this.extension = extension;
    }

    private static final OutputLocalFileExtension[] VALUES = OutputLocalFileExtension.values();
    private static final Set<String> VALUES_STRING_SET;
    private static final List<String> VALUES_STRING_LIST;

    static {
        VALUES_STRING_SET = Arrays.stream(VALUES)
                .map(format -> format.extension.toLowerCase())
                .collect(Collectors.toSet());
        VALUES_STRING_LIST = Arrays.stream(VALUES)
                .map(format -> format.extension.toLowerCase())
                .toList();
    }

    public static boolean contains(final String value) {
        return VALUES_STRING_SET.contains(value.toLowerCase());
    }

    public static List<String> getValuesStringList() {
        return List.copyOf(VALUES_STRING_LIST);
    }
}
