package academy.models.files;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public enum OutputLocalFileExtension {
    JSON("json"),
    MARKDOWN("md"),
    ADOC("adoc");

    final String extension;
    private static final OutputLocalFileExtension[] VALUES = values();
    private static final Set<String> VALUES_STRING =
            Arrays.stream(VALUES).map(ext -> ext.extension).collect(Collectors.toSet());

    OutputLocalFileExtension(String extension) {
        this.extension = extension;
    }

    public static boolean contains(String ext) {
        return VALUES_STRING.contains(ext.toLowerCase());
    }

    public static Set<String> getExtensionsInString() {
        return Set.copyOf(VALUES_STRING);
    }
}
