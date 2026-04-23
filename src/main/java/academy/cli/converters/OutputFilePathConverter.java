package academy.cli.converters;

import academy.io.input.path.LocalFilePathValidator;
import java.nio.file.Path;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import picocli.CommandLine;

public final class OutputFilePathConverter implements CommandLine.ITypeConverter<Path> {
    private static final Logger logger = LogManager.getLogger(OutputFilePathConverter.class);

    @Override
    public Path convert(String value) {
        logger.info("Trying to parse output file path: {}", value);
        Path file = Path.of(value);
        LocalFilePathValidator.validateFileForWrite(file);
        logger.info("Parsing output file path: {} is passed", value);
        return file;
    }
}
