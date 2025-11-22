package academy.output.json;

import academy.nginx.statistics.models.DateStats;
import academy.nginx.statistics.models.ResourceStats;
import academy.nginx.statistics.models.ResponseCodeStats;
import academy.nginx.statistics.models.ResponseSizeStats;
import java.util.List;
import java.util.Set;

public record JsonNginxReport(
        List<String> files,
        long totalRequestsCount,
        ResponseSizeStats responseSizeInBytes,
        List<ResourceStats> resources,
        List<ResponseCodeStats> responseCodes,
        List<DateStats> requestsPerDate,
        Set<String> uniqueProtocols) {}
