package academy.io.input.path;

import academy.models.files.FileType;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class InputFilePathsValidator {
    private static final Logger LOGGER = LoggerFactory.getLogger(InputFilePathsValidator.class);

    public static void validatePaths(List<String> paths) {
        LOGGER.info("Trying to validate file paths: {} for reading", paths);

        if (paths == null || paths.isEmpty()) {
            throw new IllegalArgumentException("Paths must not be null or empty");
        }

        for (String path : paths) {
            FileType fileType = FileClassifier.detectType(path);
            switch (fileType) {
                case REMOTE_FILE -> RemoteFilePathValidator.validateFileForRead(path);
                case LOCAL_FILE -> LocalFilePathValidator.validateFileForRead(path);
                case LOCAL_GLOB -> {
                    // далее в программе валидируются файлы, соответствующие этому шаблону
                }
            }
        }

        LOGGER.info("File paths validated successfully for reading: {}", paths);
    }
}
