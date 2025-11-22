package academy.nginx.statistics.models;

import java.util.List;

public record TotalNginxStats(
        long totalRequestsCount,
        ResponseSizeStats responseSizeInBytes,
        List<ResourceStats> resources,
        List<ResponseCodeStats> responseCodes,
        List<DateStats> requestsPerDate,
        List<String> uniqueProtocols) {}
