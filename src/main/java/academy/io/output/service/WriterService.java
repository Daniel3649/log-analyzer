package academy.io.output.service;

import academy.io.input.path.LocalFilePathValidator;
import academy.io.output.formatters.FormatterFactory;
import academy.io.output.formatters.StatsFormatter;
import academy.models.context.OutputContext;
import academy.models.files.OutputLocalFileExtension;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class WriterService {
    private static final Logger logger = LoggerFactory.getLogger(WriterService.class);

    public void write(OutputLocalFileExtension outputFormat, OutputContext context, Path outputPath) {
        LocalFilePathValidator.validateFileForWrite(outputPath);
        logger.info("Start writing stats to {}", outputPath);

        StatsFormatter formatter = FormatterFactory.createStatsFormatter(outputFormat);
        String stats = formatter.format(context);

        try {
            Files.writeString(outputPath, stats, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        logger.info("Finished writing stats to {}", outputPath);
    }
}
