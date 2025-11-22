package academy.cli.converters;

import academy.io.input.path.FilePathValidator;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;

public final class OutputFilePathConverter implements CommandLine.ITypeConverter<Path> {
    private static final Logger logger = LoggerFactory.getLogger(OutputFilePathConverter.class);

    @Override
    public Path convert(String value) throws Exception {
        logger.info("Trying to parse output file path: {}", value);
        Path file = Path.of(value);
        FilePathValidator.validateFileForWrite(file);
        logger.info("Parsing output file path: {} is passed", value);
        return file;
    }
}
