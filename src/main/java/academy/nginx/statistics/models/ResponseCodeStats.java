package academy.nginx.statistics.models;

public record ResponseCodeStats(
    int code,
    long totalResponsesCount
) {}
