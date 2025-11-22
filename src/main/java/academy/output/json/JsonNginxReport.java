package academy.output.json;

import academy.nginx.statistics.models.DateStats;
import academy.nginx.statistics.models.ResourceStats;
import academy.nginx.statistics.models.ResponseCodeStats;
import academy.nginx.statistics.models.ResponseSizeStats;
import java.util.List;

public record JsonNginxReport(
        List<String> files,
        long totalRequestsCount,
        ResponseSizeStats responseSizeInBytes,
        List<ResourceStats> resources,
        List<ResponseCodeStats> responseCodes,
        List<DateStats> requestsPerDate,
        List<String> uniqueProtocols) {}
