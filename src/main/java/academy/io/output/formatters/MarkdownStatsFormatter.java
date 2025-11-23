package academy.io.output.formatters;

import academy.io.input.source.LogSource;
import academy.models.context.OutputContext;
import academy.models.statistics.DateStats;
import academy.models.statistics.RemoteResourceStats;
import academy.models.statistics.ResponseCodeStats;
import academy.models.statistics.ResponseSizeStats;
import java.util.List;
import java.util.Set;

public class MarkdownStatsFormatter extends AbstractStatsFormatter {
    @Override
    protected void appendHeader(StringBuilder sb, OutputContext context) {
        sb.append("# Nginx log statistics").append(NEW_PARAGRAPH);
        String fromAndToDate = buildPeriodLine(context.from(), context.to());
        sb.append(fromAndToDate).append(NEW_PARAGRAPH);
    }

    @Override
    protected void appendFilesSection(StringBuilder sb, OutputContext context) {
        sb.append("## Files").append(NEW_PARAGRAPH);
        for (LogSource source : context.files()) {
            String pathInString = source.getDisplayName();
            sb.append("- `").append(pathInString).append("`").append(NEW_LINE);
        }
        sb.append(NEW_LINE);
    }

    @Override
    protected void appendSummarySection(StringBuilder sb, OutputContext context) {
        sb.append("## Summary").append(NEW_PARAGRAPH);
        sb.append("- Total requests: ")
                .append(context.totalNginxStats().totalRequestsCount())
                .append(NEW_PARAGRAPH);
    }

    @Override
    protected void appendResponseSizeSection(StringBuilder sb, OutputContext context) {
        ResponseSizeStats size = context.totalNginxStats().responseSizeInBytes();

        sb.append("### Response size in bytes").append(NEW_PARAGRAPH);
        sb.append("| Metric | Value |").append(NEW_LINE);
        sb.append("|--------|-------|").append(NEW_LINE);
        sb.append("| Average | ")
                .append(formatDouble(size.average()))
                .append(" |")
                .append(NEW_LINE);
        sb.append("| Max     | ").append(formatDouble(size.max())).append(" |").append(NEW_LINE);
        sb.append("| P95     | ").append(formatDouble(size.p95())).append(" |").append(NEW_PARAGRAPH);
    }

    @Override
    protected void appendResourcesSection(StringBuilder sb, OutputContext context) {
        List<RemoteResourceStats> resources = context.totalNginxStats().resources();
        if (resources.isEmpty()) {
            return;
        }

        sb.append("## Resources").append(NEW_PARAGRAPH);
        sb.append("| Resource | Total requests |").append(NEW_LINE);
        sb.append("|----------|----------------|").append(NEW_LINE);
        for (RemoteResourceStats r : resources) {
            sb.append("| `")
                    .append(r.resource())
                    .append("` | ")
                    .append(r.totalRequestsCount())
                    .append(" |")
                    .append(NEW_LINE);
        }
        sb.append(NEW_LINE);
    }

    @Override
    protected void appendResponseCodesSection(StringBuilder sb, OutputContext context) {
        List<ResponseCodeStats> codes = context.totalNginxStats().responseCodes();
        if (codes.isEmpty()) {
            return;
        }

        sb.append("## Response codes").append(NEW_PARAGRAPH);
        sb.append("| Code | Total responses |").append(NEW_LINE);
        sb.append("|------|-----------------|").append(NEW_LINE);
        for (ResponseCodeStats c : codes) {
            sb.append("| ")
                    .append(c.code())
                    .append(" | ")
                    .append(c.totalResponsesCount())
                    .append(" |")
                    .append(NEW_LINE);
        }
        sb.append(NEW_LINE);
    }

    @Override
    protected void appendRequestsPerDateSection(StringBuilder sb, OutputContext context) {
        List<DateStats> perDate = context.totalNginxStats().requestsPerDate();
        if (perDate.isEmpty()) {
            return;
        }

        sb.append("## Requests per date").append(NEW_PARAGRAPH);
        sb.append("| Date | Weekday | Total requests | Percentage |").append(NEW_LINE);
        sb.append("|------|---------|----------------|------------|").append(NEW_LINE);
        for (DateStats d : perDate) {
            sb.append("| ")
                    .append(d.date())
                    .append(" | ")
                    .append(d.weekday())
                    .append(" | ")
                    .append(d.totalRequestsCount())
                    .append(" | ")
                    .append(formatDouble(d.totalRequestsPercentage()))
                    .append(" |")
                    .append(NEW_LINE);
        }
        sb.append(NEW_LINE);
    }

    @Override
    protected void appendUniqueProtocolsSection(StringBuilder sb, OutputContext context) {
        Set<String> protocols = context.totalNginxStats().uniqueProtocols();
        if (protocols.isEmpty()) {
            return;
        }

        sb.append("## Unique protocols").append(NEW_PARAGRAPH);
        for (String p : protocols) {
            sb.append("- `").append(p).append("`").append(NEW_LINE);
        }
        sb.append(NEW_LINE);
    }
}
