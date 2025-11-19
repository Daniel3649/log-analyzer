package academy.httpcaller;

import java.net.URI;
import java.net.http.HttpRequest;

@FunctionalInterface
public interface RequestFactory {
    HttpRequest build(URI uri);
}
