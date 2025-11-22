package academy.io.input.path;

import academy.common.exceptions.RemoteFileException;
import academy.http.HttpCaller;
import academy.http.HttpCallersFactory;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpResponse;

public final class RemoteFilePathValidator {
    private static final int SUCCESS_MAX_CODE = 299;
    private static final int SUCCESS_MIN_CODE = 200;
    private static final HttpCaller<Void> CALLER = HttpCallersFactory.getDiscarding();

    private RemoteFilePathValidator() {}

    public static boolean isNotSuccessfulCode(int code) {
        return code < SUCCESS_MIN_CODE || code > SUCCESS_MAX_CODE;
    }

    public static void validateResourceAsReadable(URI uri) throws IOException {
        HttpResponse<Void> response = CALLER.send(uri);

        int code = response.statusCode();
        if (isNotSuccessfulCode(code)) {
            throw new RemoteFileException("HTTP " + code + " for " + uri);
        }
    }

    public static void validateResourceAsReadable(String stringUri) throws IOException {
        URI uri = URI.create(stringUri);
        validateResourceAsReadable(uri);
    }
}
