package academy.nginx.statistics.models;

public record DateStats(String date, String weekday, long totalRequestsCount, double totalRequestsPercentage) {}
