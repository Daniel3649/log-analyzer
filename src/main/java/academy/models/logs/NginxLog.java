package academy.models.logs;

import java.time.ZonedDateTime;

public record NginxLog(
        String remoteAddr,
        String remoteUser,
        ZonedDateTime timeLocal,
        HttpRequest request,
        int status,
        long bodyBytesSent,
        String httpReferer,
        String httpUserAgent) {}
