package academy.nginx.statistics.models;

import java.util.List;
import java.util.Set;

public record TotalNginxStats(
        long totalRequestsCount,
        ResponseSizeStats responseSizeInBytes,
        List<ResourceStats> resources,
        List<ResponseCodeStats> responseCodes,
        List<DateStats> requestsPerDate,
        Set<String> uniqueProtocols) {}
