package academy.io.output.formatters;

import academy.io.input.source.LogSource;
import academy.models.context.OutputContext;
import academy.models.reports.JsonReport;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.util.List;

public final class JsonStatsFormatter implements StatsFormatter {
    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Override
    public String format(OutputContext context) throws IOException {
        List<String> filesInString = getFilesInString(context);

        JsonReport report = new JsonReport(
                filesInString,
                context.totalNginxStats().totalRequestsCount(),
                context.totalNginxStats().responseSizeInBytes(),
                context.totalNginxStats().resources(),
                context.totalNginxStats().responseCodes(),
                context.totalNginxStats().requestsPerDate(),
                context.totalNginxStats().uniqueProtocols());

        return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(report);
    }

    private List<String> getFilesInString(OutputContext context) {
        return context.files().stream().map(LogSource::getPath).sorted().toList();
    }
}
