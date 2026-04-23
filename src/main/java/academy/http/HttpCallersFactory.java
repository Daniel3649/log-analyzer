package academy.http;

import java.io.InputStream;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Objects;

public final class HttpCallersFactory {
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    private HttpCallersFactory() {}

    public static HttpCaller<Void> getDiscarding(HttpClient client) {
        Objects.requireNonNull(client, "client is null");
        return new HttpCaller<>(
                client, uri -> HttpRequest.newBuilder(uri).GET().build(), HttpResponse.BodyHandlers.discarding());
    }

    public static HttpCaller<InputStream> getInputStream(HttpClient client) {
        Objects.requireNonNull(client, "client is null");
        return new HttpCaller<>(
                client, uri -> HttpRequest.newBuilder(uri).GET().build(), HttpResponse.BodyHandlers.ofInputStream());
    }

    public static HttpCaller<Void> getDiscarding() {
        return getDiscarding(CLIENT);
    }

    public static HttpCaller<InputStream> getInputStream() {
        return getInputStream(CLIENT);
    }
}
