package academy.cli.validators;

import academy.common.exceptions.FileTypeException;
import academy.io.input.path.FileClassifier;
import academy.io.input.path.FilePathValidator;
import academy.io.input.path.RemoteFilePathValidator;
import academy.models.files.FileType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import picocli.CommandLine;

public final class InputFilePathsValidator implements CommandLine.ITypeConverter<String> {
    private static final Logger logger = LogManager.getLogger(InputFilePathsValidator.class);

    @Override
    public String convert(String value) throws Exception {
        logger.info("Trying to validateDateRange path argument: {}", value);

        FileType pathType = FileClassifier.detectType(value);
        switch (pathType) {
            case REMOTE_FILE -> RemoteFilePathValidator.validateResourceAsReadable(value);
            case LOCAL_FILE -> FilePathValidator.validateFileForRead(value);
            case LOCAL_GLOB -> {}
            default -> throw new FileTypeException("File type not supported: " + pathType);
        }

        logger.info("Validating of path argument: {} is passed", value);
        return value;
    }
}
