package academy.output.service;

import academy.output.OutputContext;
import academy.output.OutputFileExtension;
import academy.output.adoc.AdocStatsFormatter;
import academy.output.json.JsonStatsFormatter;
import academy.output.markdown.MarkdownStatsFormatter;
import academy.validators.FilePathValidator;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class WriterService {
    private static final Logger logger = LoggerFactory.getLogger(WriterService.class);

    public void write(OutputFileExtension outputFormat, OutputContext context, Path outpurPath) throws IOException {
        FilePathValidator.validateFileForWrite(outpurPath);

        logger.info("Start of writing stats in {}", outpurPath);
        String stats =
                switch (outputFormat) {
                    case JSON -> new JsonStatsFormatter().format(context);
                    case MARKDOWN -> new MarkdownStatsFormatter().format(context);
                    case ADOC -> new AdocStatsFormatter().format(context);
                };

        Files.writeString(outpurPath, stats, StandardCharsets.UTF_8);
        logger.info("Finish of writing stats in {}", outpurPath);
    }
}
