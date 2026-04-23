package academy.io.input.source;

import java.io.IOException;
import java.util.stream.Stream;

public interface LogSource {
    Stream<String> lines() throws IOException;

    String getPath();

    String getDisplayName();
}
