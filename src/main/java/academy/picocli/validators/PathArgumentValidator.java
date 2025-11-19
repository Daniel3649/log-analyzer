package academy.picocli.validators;

import academy.exceptions.FileFormatException;
import academy.logsource.path.PathClassifier;
import academy.logsource.path.PathType;
import academy.validators.FilePathValidator;
import academy.validators.URIValidator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import picocli.CommandLine;
import java.io.IOException;

public final class PathArgumentValidator implements CommandLine.ITypeConverter<String> {
    private static final Logger logger = LogManager.getLogger(PathArgumentValidator.class);

    @Override
    public String convert(String value) throws Exception {
        logger.info("Trying to validate path argument: {}", value);

        PathType pathType = PathClassifier.detectType(value);
        try {
            switch (pathType) {
                case HTTP_URL -> URIValidator.validateResourceAsReadable(value);
                case LOCAL_FILE -> FilePathValidator.validateFileForRead(value);
                case UNKNOWN -> throw new IllegalArgumentException("Unknown path type: " + value);
            }
        } catch (IOException | IllegalArgumentException | FileFormatException e) {
            throw new CommandLine.TypeConversionException(e.getMessage());
        }

        logger.info("Validating of path argument: {} is passed", value);
        return value;
    }
}
