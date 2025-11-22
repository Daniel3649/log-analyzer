package academy.models.statistics;

import java.util.List;
import java.util.Set;

public record TotalStats(
        long totalRequestsCount,
        ResponseSizeStats responseSizeInBytes,
        List<RemoteResourceStats> resources,
        List<ResponseCodeStats> responseCodes,
        List<DateStats> requestsPerDate,
        Set<String> uniqueProtocols) {}
