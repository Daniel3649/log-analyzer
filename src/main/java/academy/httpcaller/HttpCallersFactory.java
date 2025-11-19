package academy.httpcaller;

import java.io.InputStream;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public final class HttpCallersFactory {
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    private HttpCallersFactory() {}

    public static HttpCaller<Void> getDiscarding(HttpClient client) {
        return new HttpCaller<>(
            client,
            uri -> HttpRequest.newBuilder(uri).GET().build(),
            HttpResponse.BodyHandlers.discarding()
        );
    }

    public static HttpCaller<InputStream> getInputStream(HttpClient client) {
        return new HttpCaller<>(
            client,
            uri -> HttpRequest.newBuilder(uri).GET().build(),
            HttpResponse.BodyHandlers.ofInputStream()
        );
    }

    public static HttpCaller<Void> getDiscarding() {
        return getDiscarding(CLIENT);
    }

    public static HttpCaller<InputStream> getInputStream() {
        return getInputStream(CLIENT);
    }
}
