package academy.logsource.parser;

import academy.exceptions.FileFormatException;
import academy.httpcaller.HttpCallersFactory;
import academy.logsource.path.PathClassifier;
import academy.logsource.path.PathType;
import academy.logsource.sources.FileLogSource;
import academy.logsource.sources.HttpLogSource;
import academy.logsource.sources.LogSource;
import academy.validators.FilePathValidator;
import academy.validators.URIValidator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public final class LogSourceParser {
    private static final Logger log = LogManager.getLogger(LogSourceParser.class);
    private static final int NOT_FOUND_INDEX = -1;

    public List<LogSource> parse(List<String> paths) throws IOException {
        log.info("Trying to parse log source paths: {}", paths);
        List<LogSource> logSources = new ArrayList<>();
        for (String path : paths) {
            log.info("Trying to add log source by path: {}", path);
            PathType type = PathClassifier.detectType(path);
            switch (type) {
                case HTTP_URL -> validateAndAddHttpResource(path, logSources);
                case LOCAL_FILE -> validateAndAddLocalFileResource(path, logSources);
                case LOCAL_GLOB -> validateAndAddFileResources(path, logSources);
                case UNKNOWN -> throw new IllegalArgumentException("Incorrect file path for read: " + path);
            }
        }
        log.info("Parsing of log source paths: {} is passed", paths);
        return logSources;
    }

    private void validateAndAddHttpResource(String path, List<LogSource> logSources) throws IOException {
        URIValidator.validateResourceAsReadable(path);
        LogSource logSource = new HttpLogSource(path, HttpCallersFactory.getInputStream());
        logSources.add(logSource);
        log.info("Added remote file {} into log sources", path);
    }

    private void validateAndAddLocalFileResource(String path, List<LogSource> logSources) throws IOException {
        FilePathValidator.validateFileForRead(path);
        LogSource logSource = new FileLogSource(path);
        logSources.add(logSource);
        log.info("Added local file {} into log sources", path);
    }

    private void validateAndAddFileResources(String stringPathPattern, List<LogSource> logSources) throws IOException {
        Path patternPath = Paths.get(stringPathPattern);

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
            if (PathClassifier.containsGlobMeta(segment)) {
                return numb;
            }
        }
        return NOT_FOUND_INDEX;
    }

    private Path getPrefixPathWithoutGlob(Path patternPath, int firstSegmentWithGlob) {
        Path root = patternPath.getRoot();
        final int firstSegment = 0;
        if (firstSegmentWithGlob == firstSegment) {
            return (root != null) ? root : Paths.get(".");
        } else {
            Path prefix = patternPath.subpath(firstSegment, firstSegmentWithGlob);
            return (root != null) ? root.resolve(prefix) : prefix;
        }
    }

    private Path getSuffixPathWithGlob(Path patternPath, int firstSegmentWithGlob) {
        int nameCount = patternPath.getNameCount();
        return patternPath.subpath(firstSegmentWithGlob, nameCount);
    }

    private void addSuitableFilesResources(Path prefixPathWithoutGlob, Path suffixPathWithGlob,
                                           List<LogSource> logSources) throws IOException {
        FileSystem fileSystem = prefixPathWithoutGlob.getFileSystem();
        PathMatcher matcher = fileSystem.getPathMatcher("glob:" + suffixPathWithGlob.toString());

        try (Stream<Path> paths = Files.walk(prefixPathWithoutGlob)) {
            paths.forEach(path -> {
                    Path relativePath = prefixPathWithoutGlob.relativize(path);
                    if (matcher.matches(relativePath)) {
                        try {
                            FilePathValidator.validateFileForRead(path);
                            LogSource logSource = new FileLogSource(path.toString());
                            logSources.add(logSource);
                            log.info("Added local file {} into log sources", path);
                        } catch (IOException | FileFormatException e) {
                            log.warn("Failed to add local file: {}. {}", path, e.getMessage());
                        }
                    }
                });
        }
    }
}
