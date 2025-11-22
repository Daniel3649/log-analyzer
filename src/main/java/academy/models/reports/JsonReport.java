package academy.models.reports;

import academy.models.statistics.DateStats;
import academy.models.statistics.RemoteResourceStats;
import academy.models.statistics.ResponseCodeStats;
import academy.models.statistics.ResponseSizeStats;
import java.util.List;
import java.util.Set;

public record JsonReport(
        List<String> files,
        long totalRequestsCount,
        ResponseSizeStats responseSizeInBytes,
        List<RemoteResourceStats> resources,
        List<ResponseCodeStats> responseCodes,
        List<DateStats> requestsPerDate,
        Set<String> uniqueProtocols) {}
