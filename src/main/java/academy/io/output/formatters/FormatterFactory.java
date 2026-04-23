package academy.io.output.formatters;

import academy.models.files.OutputLocalFileExtension;

public final class FormatterFactory {
    public static StatsFormatter createStatsFormatter(OutputLocalFileExtension extension) {
        return switch (extension) {
            case JSON -> new JsonStatsFormatter();
            case MARKDOWN -> new MarkdownStatsFormatter();
            case ADOC -> new AdocStatsFormatter();
        };
    }
}
