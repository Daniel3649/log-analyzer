package academy.io.input.source;

import academy.common.exceptions.LocalFileException;
import academy.http.HttpCallersFactory;
import academy.io.input.path.FileClassifier;
import academy.io.input.path.FilePathValidator;
import academy.io.input.path.RemoteFilePathValidator;
import academy.models.files.FileType;
import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class LogSourceParser {
    private static final Logger log = LogManager.getLogger(LogSourceParser.class);
    private static final int NOT_FOUND_INDEX = -1;

    public List<LogSource> parse(List<String> paths) throws IOException {
        List<LogSource> logSources = new ArrayList<>();
        for (String path : paths) {
            log.info("Trying to add log source by path: {}", path);

            FileType type = FileClassifier.detectType(path);
            switch (type) {
                case REMOTE_FILE -> validateAndAddHttpResource(path, logSources);
                case LOCAL_GLOB -> validateAndAddFileResources(path, logSources);
                case LOCAL_FILE -> validateAndAddLocalFileResource(path, logSources);
            }

            log.info("Trying to add log source by path: {} is passed", path);
        }
        return logSources;
    }

    private void validateAndAddHttpResource(String path, List<LogSource> logSources) throws IOException {
        RemoteFilePathValidator.validateResourceAsReadable(path);
        LogSource logSource = new RemoteFileLogSource(path, HttpCallersFactory.getInputStream());
        logSources.add(logSource);
    }

    private void validateAndAddLocalFileResource(String path, List<LogSource> logSources) {
        FilePathValidator.validateFileForRead(path);
        LogSource logSource = new LocalFileLogSource(path);
        logSources.add(logSource);
    }

    private void validateAndAddFileResources(String stringPathPattern, List<LogSource> logSources) throws IOException {
        Path patternPath = Path.of(stringPathPattern);

        int firstPathSegmentWithGlob = getFirstPathSegmentWithGlob(patternPath);
        if (firstPathSegmentWithGlob == NOT_FOUND_INDEX) {
            validateAndAddLocalFileResource(stringPathPattern, logSources);
            return;
        }

        Path prefixPathWithoutGlob = getPrefixPathWithoutGlob(patternPath, firstPathSegmentWithGlob);
        FilePathValidator.validateDirectory(prefixPathWithoutGlob);

        Path suffixPathWithGlob = getSuffixPathWithGlob(patternPath, firstPathSegmentWithGlob);
        addSuitableFilesResources(prefixPathWithoutGlob, suffixPathWithGlob, logSources);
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
        final int firstSegment = 0;
        if (firstSegmentWithGlob == firstSegment) {
            return (root != null) ? root : Path.of(".");
        } else {
            Path prefix = patternPath.subpath(firstSegment, firstSegmentWithGlob);
            return (root != null) ? root.resolve(prefix) : prefix;
        }
    }

    private Path getSuffixPathWithGlob(Path patternPath, int firstSegmentWithGlob) {
        int nameCount = patternPath.getNameCount();
        return patternPath.subpath(firstSegmentWithGlob, nameCount);
    }

    private void addSuitableFilesResources(
            Path prefixPathWithoutGlob, Path suffixPathWithGlob, List<LogSource> logSources) throws IOException {
        FileSystem fileSystem = prefixPathWithoutGlob.getFileSystem();
        PathMatcher matcher = fileSystem.getPathMatcher("glob:" + suffixPathWithGlob.toString());

        try (Stream<Path> paths = Files.walk(prefixPathWithoutGlob)) {
            paths.forEach(path -> {
                Path relativePath = prefixPathWithoutGlob.relativize(path);
                if (matcher.matches(relativePath)) {
                    try {
                        FilePathValidator.validateFileForRead(path);
                        LogSource logSource = new LocalFileLogSource(path.toString());
                        logSources.add(logSource);
                    } catch (LocalFileException e) {
                        log.warn("Failed to add local file: {}. {}", path, e.getMessage());
                    }
                }
            });
        }
    }
}
