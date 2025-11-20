package academy.nginx.models;

import java.util.Optional;

public record HttpRequest(
    String method,
    String uri,
    String protocol
) {
    public static Optional<HttpRequest> parse(String raw) {
        if (isAbsence(raw)) { return Optional.empty(); }

        String[] parts = raw.split(" ");
        if (parts.length != 3) { return Optional.empty(); }

        String method = parts[0].trim();
        String uri = parts[1].trim();
        String protocol = parts[2].trim();

        if (method.isEmpty() || uri.isEmpty() || protocol.isEmpty()) { return Optional.empty(); }

        return Optional.of(new HttpRequest(method, uri, protocol));
    }

    private static boolean isAbsence(String raw) {
        return raw == null || raw.isBlank() || "-".equals(raw);
    }
}
