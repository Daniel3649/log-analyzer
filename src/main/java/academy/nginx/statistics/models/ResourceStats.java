package academy.nginx.statistics.models;

public record ResourceStats(
    String resource,
    Long totalRequestsCount
) {}
