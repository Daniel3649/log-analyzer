package academy.nginx.statistics.models;

public record ResponseSizeStats(
    double average,
    long max,
    double p95
) {}
