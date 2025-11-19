package academy.httpcaller;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public final class HttpCaller<R> {
    private final HttpClient client;
    private final RequestFactory requestFactory;
    private final HttpResponse.BodyHandler<R> bodyHandler;

    public HttpCaller(HttpClient client,
                      RequestFactory requestFactory,
                      HttpResponse.BodyHandler<R> bodyHandler) {
        this.client = client;
        this.requestFactory = requestFactory;
        this.bodyHandler = bodyHandler;
    }

    public HttpResponse<R> send(URI uri) throws IOException {
        HttpRequest request = requestFactory.build(uri);
        try {
            return client.send(request, bodyHandler);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("HTTP request interrupted: " + uri, e);
        }
    }



}
