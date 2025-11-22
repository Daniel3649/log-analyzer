package academy.picocli.converters;

import academy.validators.FilePathValidator;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;

public final class OutputFileConverter implements CommandLine.ITypeConverter<Path> {
    private static final Logger logger = LoggerFactory.getLogger(OutputFileConverter.class);

    @Override
    public Path convert(String value) throws Exception {
        logger.info("Trying to parse output file path: {}", value);
        Path file = Paths.get(value);
        FilePathValidator.validateFileForWrite(file);
        logger.info("Parsing output file path: {} is passed", value);
        return file;
    }
}
