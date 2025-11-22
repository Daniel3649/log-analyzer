package academy.nginx.statistics.models;

public record DateStats(
    String date,
    String dayOfWeek,
    long totalRequestsCount,
    double totalRequestsPercentage
) {}
