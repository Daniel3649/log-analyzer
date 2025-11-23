package academy.http;

import academy.common.exceptions.HttpCallException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Objects;

public final class HttpCaller<R> {
    private final HttpClient client;
    private final RequestFactory requestFactory;
    private final HttpResponse.BodyHandler<R> bodyHandler;

    public HttpCaller(HttpClient client, RequestFactory requestFactory, HttpResponse.BodyHandler<R> bodyHandler) {
        this.client = Objects.requireNonNull(client, "client is null");
        this.requestFactory = Objects.requireNonNull(requestFactory, "requestFactory is null");
        this.bodyHandler = Objects.requireNonNull(bodyHandler, "bodyHandler is null");
    }

    public HttpResponse<R> send(URI uri) {
        Objects.requireNonNull(uri, "uri is null");
        HttpRequest request = requestFactory.build(uri);
        try {
            return client.send(request, bodyHandler);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new HttpCallException("HTTP request interrupted: " + uri, e);
        } catch (IOException e) {
            throw new HttpCallException("I/O error during HTTP request: " + uri, e);
        }
    }
}
