package academy.logsource.sources;

import academy.exceptions.RemoteFileException;
import academy.httpcaller.HttpCaller;
import academy.validators.URIValidator;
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

public final class HttpLogSource implements LogSource {
    private final URI uri;
    private final HttpCaller<InputStream> caller;

    public HttpLogSource(URI uri, HttpCaller<InputStream> caller) {
        this.uri = uri;
        this.caller = caller;
    }

    public HttpLogSource(String uri, HttpCaller<InputStream> caller) {
        this(URI.create(uri), caller);
    }

    @Override
    public String getPath() {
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
        if (URIValidator.isNotSuccessfulCode(code)) {
            InputStream responseBody = response.body();
            try {
                responseBody.close();
            } catch (IOException ignore) {
            }
            throw new RemoteFileException("HTTP " + code + " for " + uri);
        }
    }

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

        HttpLogSource that = (HttpLogSource) o;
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
