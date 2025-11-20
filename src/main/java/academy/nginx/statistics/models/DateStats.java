package academy.nginx.statistics.models;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZonedDateTime;

public record DateStats(
    LocalDate date,
    DayOfWeek dayOfWeek,
    long totalRequestsCount,
    double totalRequestsPercentage
) {}
