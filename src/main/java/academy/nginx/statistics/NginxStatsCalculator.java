package academy.nginx.statistics;

import academy.date.DateTimeFormats;
import academy.nginx.models.NginxLog;
import academy.nginx.statistics.models.DateStats;
import academy.nginx.statistics.models.ResourceStats;
import academy.nginx.statistics.models.ResponseCodeStats;
import academy.nginx.statistics.models.ResponseSizeStats;
import academy.nginx.statistics.models.TotalNginxStats;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class NginxStatsCalculator {
    private static final double PERCENTAGE_MULTIPLIER = 100.0;
    private static final double PERCENTILE_95_VALUE = 0.95;
    private static final int ZERO_BASED_INDEX_OFFSET = 1;
    private static final int TOP_RESOURCES_LIMIT = 10;
    private static final long SINGLE_OCCURRENCE = 1L;
    private static final long NO_REQUESTS = 0L;
    private static final double ZERO_AVERAGE_BODY_SIZE = 0.0;
    private static final long ZERO_BODY_SIZE = 0L;
    private static final long INITIAL_MAX_BODY_BYTES = Long.MIN_VALUE;

    private static final Logger logger = LogManager.getLogger(NginxStatsCalculator.class);

    public TotalNginxStats calculate(Stream<NginxLog> logs) {
        logger.info("Start calculating Nginx stats");
        IntermediateNginxStats stats = new IntermediateNginxStats();
        logs.sequential().forEach(stats::add);
        TotalNginxStats totalNginxStats = convertIntermediateToTotalStats(stats);
        logger.info("Finish calculating Nginx stats");
        return totalNginxStats;
    }

    private TotalNginxStats convertIntermediateToTotalStats(IntermediateNginxStats stats) {
        if (stats.totalRequests == NO_REQUESTS) {
            return createEmptyStatistics();
        }

        ResponseSizeStats responseSizeStats = createResponseSizeStats(stats);
        List<ResourceStats> popularUriStats = get10MostPopularUriStats(stats);
        List<ResponseCodeStats> responseCodeStats = getResponseCodeStats(stats);
        List<DateStats> dateStats = getDateStats(stats);

        return new TotalNginxStats(
                stats.totalRequests, responseSizeStats, popularUriStats, responseCodeStats, dateStats, stats.protocols);
    }

    private TotalNginxStats createEmptyStatistics() {
        return new TotalNginxStats(
                NO_REQUESTS,
                new ResponseSizeStats(ZERO_AVERAGE_BODY_SIZE, ZERO_BODY_SIZE, ZERO_BODY_SIZE),
                List.of(),
                List.of(),
                List.of(),
                Set.of());
    }

    private ResponseSizeStats createResponseSizeStats(IntermediateNginxStats stats) {
        double averageBodyBytes = calculateAverage(stats);
        double percentile95 = calculatePercentile95(stats);
        return new ResponseSizeStats(averageBodyBytes, stats.maxBodyBytes, percentile95);
    }

    private double calculateAverage(IntermediateNginxStats stats) {
        double average = ((double) stats.sumBodyBytes) / stats.totalRequests;
        return roundTo2Decimals(average);
    }

    private double roundTo2Decimals(double value) {
        return Math.round(value * PERCENTAGE_MULTIPLIER) / PERCENTAGE_MULTIPLIER;
    }

    private double calculatePercentile95(IntermediateNginxStats stats) {
        List<Long> sorted = stats.allBodyBytes.stream().sorted().toList();

        int n = sorted.size();
        double p = 0.95;

        double h = (n - 1) * p + 1;
        int j = (int) Math.floor(h);
        double g = h - j;

        if (j <= 1) {
            return sorted.getFirst();
        }
        if (j >= n) {
            return sorted.get(n - 1);
        }

        double lower = sorted.get(j - 1);
        double upper = sorted.get(j);
        return lower + g * (upper - lower);
    }

    private List<ResourceStats> get10MostPopularUriStats(IntermediateNginxStats stats) {
        return stats.uriCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(TOP_RESOURCES_LIMIT)
                .map(e -> new ResourceStats(e.getKey(), e.getValue()))
                .toList();
    }

    private List<ResponseCodeStats> getResponseCodeStats(IntermediateNginxStats stats) {
        return stats.statusCounts.entrySet().stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
                .map(e -> new ResponseCodeStats(e.getKey(), e.getValue()))
                .toList();
    }

    private List<DateStats> getDateStats(IntermediateNginxStats stats) {
        return stats.dateCounts.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> {
                    String date = e.getKey().format(DateTimeFormatter.ISO_LOCAL_DATE);
                    String dayOfWeek = e.getKey().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
                    ;
                    double percentWithoutRound = PERCENTAGE_MULTIPLIER * e.getValue() / (double) stats.totalRequests;
                    double percent = roundTo2Decimals(percentWithoutRound);
                    return new DateStats(date, dayOfWeek, e.getValue(), percent);
                })
                .toList();
    }

    private static class IntermediateNginxStats {
        private long totalRequests = 0;
        private long sumBodyBytes = 0;
        private long maxBodyBytes = INITIAL_MAX_BODY_BYTES;
        private final List<Long> allBodyBytes = new ArrayList<>();

        private final Map<Integer, Long> statusCounts = new HashMap<>();
        private final Map<String, Long> uriCounts = new HashMap<>();
        private final Map<LocalDate, Long> dateCounts = new HashMap<>();
        private final Set<String> protocols = new HashSet<>();

        public void add(NginxLog log) {
            totalRequests++;

            long size = log.bodyBytesSent();
            sumBodyBytes += size;

            if (size > maxBodyBytes) {
                maxBodyBytes = size;
            }
            allBodyBytes.add(size);

            statusCounts.merge(log.status(), SINGLE_OCCURRENCE, Long::sum);

            String uri = log.request().uri();
            uriCounts.merge(uri, SINGLE_OCCURRENCE, Long::sum);

            LocalDate date = log.timeLocal()
                    .withZoneSameInstant(DateTimeFormats.APP_ZONE_ID)
                    .toLocalDate();

            dateCounts.merge(date, SINGLE_OCCURRENCE, Long::sum);

            protocols.add(log.request().protocol());
        }
    }
}
