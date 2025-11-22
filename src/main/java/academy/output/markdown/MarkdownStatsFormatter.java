package academy.output.markdown;

import academy.logsource.sources.LogSource;
import academy.nginx.statistics.models.DateStats;
import academy.nginx.statistics.models.ResourceStats;
import academy.nginx.statistics.models.ResponseCodeStats;
import academy.nginx.statistics.models.ResponseSizeStats;
import academy.output.OutputContext;
import academy.output.StatsFormatter;
import academy.output.utils.FormatterUtils;
import java.io.IOException;

public final class MarkdownStatsFormatter implements StatsFormatter {
    private static final String NEW_PARAGRAPH = System.lineSeparator() + System.lineSeparator();
    private static final String NEW_LINE = System.lineSeparator();

    @Override
    public String format(OutputContext context) throws IOException {
        StringBuilder sb = new StringBuilder();

        appendHeader(sb, context);
        appendFilesSection(sb, context);
        appendSummarySection(sb, context);
        appendResponseSizeSection(sb, context);
        appendResourcesSection(sb, context);
        appendResponseCodesSection(sb, context);
        appendRequestsPerDateSection(sb, context);
        appendUniqueProtocolsSection(sb, context);

        return sb.toString();
    }

    private void appendHeader(StringBuilder sb, OutputContext context) {
        sb.append("# Nginx log statistics").append(NEW_PARAGRAPH);
        String fromAndToDate = FormatterUtils.buildPeriodLine(context.from(), context.to());
        sb.append(fromAndToDate).append(NEW_PARAGRAPH);
    }

    private void appendFilesSection(StringBuilder sb, OutputContext context) {
        sb.append("## Files").append(NEW_PARAGRAPH);
        for (LogSource source : context.files()) {
            String pathInString = source.getPath();
            sb.append("- `").append(pathInString).append("`").append(NEW_LINE);
        }
        sb.append(NEW_LINE);
    }

    private void appendSummarySection(StringBuilder sb, OutputContext context) {
        sb.append("## Summary").append(NEW_PARAGRAPH);
        sb.append("- Total requests: ")
                .append(context.totalNginxStats().totalRequestsCount())
                .append(NEW_PARAGRAPH);
    }

    private void appendResponseSizeSection(StringBuilder sb, OutputContext context) {
        ResponseSizeStats size = context.totalNginxStats().responseSizeInBytes();

        sb.append("### Response size in bytes").append(NEW_PARAGRAPH);
        sb.append("| Metric | Value |").append(NEW_LINE);
        sb.append("|--------|-------|").append(NEW_LINE);
        sb.append("| Average | ")
                .append(FormatterUtils.formatDouble(size.average()))
                .append(" |")
                .append(NEW_LINE);
        sb.append("| Max     | ")
                .append(FormatterUtils.formatDouble(size.max()))
                .append(" |")
                .append(NEW_LINE);
        sb.append("| P95     | ")
                .append(FormatterUtils.formatDouble(size.p95()))
                .append(" |")
                .append(NEW_PARAGRAPH);
    }

    private void appendResourcesSection(StringBuilder sb, OutputContext context) {
        var resources = context.totalNginxStats().resources();
        if (resources.isEmpty()) {
            return;
        }

        sb.append("## Resources").append(NEW_PARAGRAPH);
        sb.append("| Resource | Total requests |").append(NEW_LINE);
        sb.append("|----------|----------------|").append(NEW_LINE);
        for (ResourceStats r : resources) {
            sb.append("| `")
                    .append(r.resource())
                    .append("` | ")
                    .append(r.totalRequestsCount())
                    .append(" |")
                    .append(NEW_LINE);
        }
        sb.append(NEW_LINE);
    }

    private void appendResponseCodesSection(StringBuilder sb, OutputContext context) {
        var codes = context.totalNginxStats().responseCodes();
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

    private void appendRequestsPerDateSection(StringBuilder sb, OutputContext context) {
        var perDate = context.totalNginxStats().requestsPerDate();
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
                    .append(d.dayOfWeek())
                    .append(" | ")
                    .append(d.totalRequestsCount())
                    .append(" | ")
                    .append(FormatterUtils.formatDouble(d.totalRequestsPercentage()))
                    .append(" |")
                    .append(NEW_LINE);
        }
        sb.append(NEW_LINE);
    }

    private void appendUniqueProtocolsSection(StringBuilder sb, OutputContext context) {
        var protocols = context.totalNginxStats().uniqueProtocols();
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
