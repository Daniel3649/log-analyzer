package academy.io.input.source;

import academy.common.exceptions.RemoteFileException;
import academy.http.HttpCaller;
import academy.io.input.path.RemoteFilePathValidator;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.stream.Stream;

public final class RemoteFileLogSource implements LogSource {
    private final URI uri;
    private final HttpCaller<InputStream> caller;

    public RemoteFileLogSource(URI uri, HttpCaller<InputStream> caller) {
        this.uri = Objects.requireNonNull(uri);
        this.caller = Objects.requireNonNull(caller);
    }

    public RemoteFileLogSource(String uri, HttpCaller<InputStream> caller) {
        this(URI.create(uri), caller);
    }

    @Override
    public String getPath() {
        if (uri == null) {
            throw new IllegalStateException("uri must not be null");
        }
        return uri.getPath();
    }

    @Override
    public Stream<String> lines() throws IOException {
        HttpResponse<InputStream> response = caller.send(uri);
        checkResponseCode(response);
        return convertResponseBodyToStringStream(response);
    }

    private void checkResponseCode(HttpResponse<InputStream> response) {
        int code = response.statusCode();
        if (RemoteFilePathValidator.isNotSuccessfulCode(code)) {
            InputStream responseBody = response.body();
            try {
                responseBody.close();
            } catch (IOException e) {
                throw new UncheckedIOException("I/O error while closing HTTP response body for " + uri, e);
            }
            throw new RemoteFileException("HTTP " + code + " for " + uri);
        }
    }

    @SuppressFBWarnings(
            value = "OS_OPEN_STREAM",
            justification = "InputStream закрывается через onClose() у возвращаемого Stream")
    private Stream<String> convertResponseBodyToStringStream(HttpResponse<InputStream> response) {
        InputStream body = response.body();
        BufferedReader reader = new BufferedReader(new InputStreamReader(body, StandardCharsets.UTF_8));
        return reader.lines().onClose(() -> {
            try {
                reader.close();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        RemoteFileLogSource that = (RemoteFileLogSource) o;
        return uri.equals(that.uri);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uri);
    }

    @Override
    public String toString() {
        return uri.toString();
    }
}
