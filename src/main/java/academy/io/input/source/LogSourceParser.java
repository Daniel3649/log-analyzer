package academy.io.input.source;

import academy.common.exceptions.LocalFileException;
import academy.http.HttpCallersFactory;
import academy.io.input.path.FileClassifier;
import academy.io.input.path.LocalFilePathValidator;
import academy.io.input.path.RemoteFilePathValidator;
import academy.models.files.FileType;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class LogSourceParser {
    private static final Logger LOGGER = LogManager.getLogger(LogSourceParser.class);
    private static final int NOT_FOUND_INDEX = -1;
    private static final int FIRST_SEGMENT_INDEX = 0;

    public List<LogSource> parse(List<String> paths) {
        Objects.requireNonNull(paths, "paths must not be null");
        List<LogSource> logSources = new ArrayList<>();

        for (String path : paths) {
            LOGGER.info("Trying to add log source by path: {}", path);

            FileType type = FileClassifier.detectType(path);
            switch (type) {
                case REMOTE_FILE -> validateAndAddHttpResource(path, logSources);
                case LOCAL_GLOB -> validateAndAddFileResources(path, logSources);
                case LOCAL_FILE -> validateAndAddLocalFileResource(path, logSources);
            }

            LOGGER.info("Adding log source by path '{}' is completed", path);
        }
        return logSources;
    }

    private void validateAndAddHttpResource(String path, List<LogSource> logSources) {
        RemoteFilePathValidator.validateFileForRead(path);
        LogSource logSource = new RemoteFileLogSource(URI.create(path), HttpCallersFactory.getInputStream());
        logSources.add(logSource);
    }

    private void validateAndAddLocalFileResource(String path, List<LogSource> logSources) {
        LocalFilePathValidator.validateFileForRead(path);
        LogSource logSource = new LocalFileLogSource(Path.of(path));
        logSources.add(logSource);
    }

    private void validateAndAddFileResources(String patternPathInString, List<LogSource> logSources) {
        Path patternPath = Path.of(patternPathInString);

        int firstPathSegmentWithGlob = getFirstPathSegmentWithGlob(patternPath);
        if (firstPathSegmentWithGlob == NOT_FOUND_INDEX) {
            validateAndAddLocalFileResource(patternPathInString, logSources);
            return;
        }

        Path prefixPathWithoutGlob = getPrefixPathWithoutGlob(patternPath, firstPathSegmentWithGlob);
        LocalFilePathValidator.validateDirectory(prefixPathWithoutGlob);

        Path suffixPathWithGlob = getSuffixPathWithGlob(patternPath, firstPathSegmentWithGlob);

        int beforeLogSourceCount = logSources.size();
        addMatchedFileResources(prefixPathWithoutGlob, suffixPathWithGlob, logSources);
        int afterLogSourceCount = logSources.size();

        if (afterLogSourceCount == beforeLogSourceCount) {
            LOGGER.warn("No files matched pattern: {}", patternPathInString);
        }
    }

    private int getFirstPathSegmentWithGlob(Path patternPath) {
        int nameCount = patternPath.getNameCount();
        for (int numb = 0; numb < nameCount; numb++) {
            String segment = patternPath.getName(numb).toString();
            if (FileClassifier.containsGlobChars(segment)) {
                return numb;
            }
        }
        return NOT_FOUND_INDEX;
    }

    private Path getPrefixPathWithoutGlob(Path patternPath, int firstSegmentWithGlob) {
        Path root = patternPath.getRoot();
        if (firstSegmentWithGlob == FIRST_SEGMENT_INDEX) {
            return (root != null) ? root : Path.of(".");
        } else {
            Path prefix = patternPath.subpath(FIRST_SEGMENT_INDEX, firstSegmentWithGlob);
            return (root != null) ? root.resolve(prefix) : prefix;
        }
    }

    private Path getSuffixPathWithGlob(Path patternPath, int firstSegmentWithGlob) {
        int nameCount = patternPath.getNameCount();
        return patternPath.subpath(firstSegmentWithGlob, nameCount);
    }

    private void addMatchedFileResources(
            Path prefixPathWithoutGlob, Path suffixPathWithGlob, List<LogSource> logSources) {
        FileSystem fileSystem = prefixPathWithoutGlob.getFileSystem();
        PathMatcher matcher = fileSystem.getPathMatcher("glob:" + suffixPathWithGlob.toString());

        try (Stream<Path> paths = Files.walk(prefixPathWithoutGlob)) {
            paths.forEach(path -> {
                Path relativePath = prefixPathWithoutGlob.relativize(path);
                if (matcher.matches(relativePath)) {
                    try {
                        LocalFilePathValidator.validateFileForRead(path);
                        LogSource logSource = new LocalFileLogSource(path);
                        logSources.add(logSource);
                    } catch (LocalFileException e) {
                        LOGGER.warn("Failed to add local file: {}. {}", path, e.getMessage());
                    }
                }
            });
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
