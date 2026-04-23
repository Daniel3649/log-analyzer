package academy.models.files;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public enum OutputLocalFileExtension {
    JSON("json"),
    MARKDOWN("md"),
    ADOC("ad");

    private final String extension;
    private static final Set<String> VALUES_STRING =
            Arrays.stream(values()).map(e -> e.extension.toLowerCase()).collect(Collectors.toUnmodifiableSet());

    OutputLocalFileExtension(String extension) {
        this.extension = extension;
    }

    public boolean matches(String extension) {
        return extension.equalsIgnoreCase(this.extension);
    }

    public static boolean contains(String ext) {
        if (ext == null) {
            return false;
        }
        return VALUES_STRING.contains(ext.toLowerCase());
    }

    public static Set<String> getExtensionsInString() {
        return Set.copyOf(VALUES_STRING);
    }
}
