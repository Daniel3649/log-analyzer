package academy.nginx.models;

import java.util.Optional;

public record HttpRequest(String method, String uri, String protocol) {
    private static final int REQUEST_PARTS = 3;
    private static final int METHOD_INDEX = 0;
    private static final int URI_INDEX = 1;
    private static final int PROTOCOL_INDEX = 2;

    public static Optional<HttpRequest> parse(String raw) {
        if (isAbsence(raw)) {
            return Optional.empty();
        }

        String[] parts = raw.split(" ");
        if (parts.length != REQUEST_PARTS) {
            return Optional.empty();
        }

        String method = parts[METHOD_INDEX].trim();
        String uri = parts[URI_INDEX].trim();
        String protocol = parts[PROTOCOL_INDEX].trim();

        if (method.isEmpty() || uri.isEmpty() || protocol.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(new HttpRequest(method, uri, protocol));
    }

    private static boolean isAbsence(String raw) {
        return raw == null || raw.isBlank() || "-".equals(raw);
    }
}
