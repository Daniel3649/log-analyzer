package academy.io.input.path;

import academy.common.exceptions.RemoteFileException;
import academy.http.HttpCaller;
import academy.http.HttpCallersFactory;
import java.net.URI;
import java.net.http.HttpResponse;
import java.util.Objects;

public final class RemoteFilePathValidator {
    private static final int SUCCESS_MAX_CODE = 299;
    private static final int SUCCESS_MIN_CODE = 200;
    private static final HttpCaller<Void> CALLER = HttpCallersFactory.getDiscarding();

    private RemoteFilePathValidator() {}

    public static boolean isNot2xxSuccess(int code) {
        return code < SUCCESS_MIN_CODE || code > SUCCESS_MAX_CODE;
    }

    public static void validateFileForRead(URI uri) {
        validateFileForRead(uri, CALLER);
    }

    public static void validateFileForRead(URI uri, HttpCaller<Void> caller) {
        HttpResponse<Void> response;
        response = caller.send(uri);

        int code = response.statusCode();
        if (isNot2xxSuccess(code)) {
            throw new RemoteFileException("HTTP " + code + " for " + uri);
        }
    }

    public static void validateFileForRead(String path) {
        Objects.requireNonNull(path, "Path is null");
        URI uri = URI.create(path);
        validateFileForRead(uri);
    }
}
