package academy.statistics;

import academy.config.DateTimeFormats;
import academy.models.logs.NginxLog;
import academy.models.statistics.DateStats;
import academy.models.statistics.RemoteResourceStats;
import academy.models.statistics.ResponseCodeStats;
import academy.models.statistics.ResponseSizeStats;
import academy.models.statistics.TotalStats;
import java.math.BigDecimal;
import java.math.RoundingMode;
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

public final class StatsCalculator {
    private static final double HUNDRED = 100.0;
    private static final int TOP_RESOURCES_LIMIT = 10;
    private static final long SINGLE_OCCURRENCE = 1L;
    private static final long NO_REQUESTS = 0L;
    private static final double ZERO_AVERAGE_BODY_SIZE = 0.0;
    private static final long ZERO_BODY_SIZE = 0L;
    private static final long INITIAL_MAX_BODY_BYTES = Long.MIN_VALUE;
    private static final double PERCENTILE_95 = 0.95;

    private static final Logger logger = LogManager.getLogger(StatsCalculator.class);

    public TotalStats calculate(Stream<NginxLog> logs) {
        logger.info("Start calculating Nginx stats");
        IntermediateNginxStats stats = new IntermediateNginxStats();
        logs.sequential().forEach(stats::add);
        TotalStats totalNginxStats = convertIntermediateToTotalStats(stats);
        logger.info("Finish calculating Nginx stats");
        return totalNginxStats;
    }

    private TotalStats convertIntermediateToTotalStats(IntermediateNginxStats stats) {
        if (stats.totalRequests == NO_REQUESTS) {
            return createEmptyStatistics();
        }

        ResponseSizeStats responseSizeStats = createResponseSizeStats(stats);
        List<RemoteResourceStats> popularUriStats = get10MostPopularUriStats(stats);
        List<ResponseCodeStats> responseCodeStats = getResponseCodeStats(stats);
        List<DateStats> dateStats = getDateStats(stats);

        return new TotalStats(
                stats.totalRequests, responseSizeStats, popularUriStats, responseCodeStats, dateStats, stats.protocols);
    }

    private TotalStats createEmptyStatistics() {
        return new TotalStats(
                NO_REQUESTS,
                new ResponseSizeStats(ZERO_AVERAGE_BODY_SIZE, ZERO_BODY_SIZE, ZERO_BODY_SIZE),
                List.of(),
                List.of(),
                List.of(),
                Set.of());
    }

    private ResponseSizeStats createResponseSizeStats(IntermediateNginxStats stats) {
        double averageBodyBytes = calculateAverage(stats);
        double percentile95 = roundTo2Decimals(calculatePercentile95(stats));
        return new ResponseSizeStats(averageBodyBytes, stats.maxBodyBytes, percentile95);
    }

    private double calculateAverage(IntermediateNginxStats stats) {
        double average = ((double) stats.sumBodyBytes) / stats.totalRequests;
        return roundTo2Decimals(average);
    }

    private double roundTo2Decimals(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private double calculatePercentile95(IntermediateNginxStats stats) {
        List<Long> sortedBodySizes = stats.allBodyBytes.stream().sorted().toList();

        int count = sortedBodySizes.size();
        if (count == 0) {
            return 0.0;
        }

        double rank = (count - 1) * PERCENTILE_95 + 1;
        int baseIndex = (int) Math.floor(rank);
        double fraction = rank - baseIndex;

        if (baseIndex <= 1) {
            return sortedBodySizes.getFirst();
        }
        if (baseIndex >= count) {
            return sortedBodySizes.get(count - 1);
        }

        double lower = sortedBodySizes.get(baseIndex - 1);
        double upper = sortedBodySizes.get(baseIndex);

        return lower + fraction * (upper - lower);
    }

    private List<RemoteResourceStats> get10MostPopularUriStats(IntermediateNginxStats stats) {
        return stats.uriCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(TOP_RESOURCES_LIMIT)
                .map(e -> new RemoteResourceStats(e.getKey(), e.getValue()))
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

                    double percentWithoutRound = HUNDRED * e.getValue() / (double) stats.totalRequests;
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
