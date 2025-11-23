package academy.io.output.formatters;

import academy.config.DateTimeFormats;
import academy.models.context.OutputContext;
import java.io.IOException;
import java.time.LocalDate;

public abstract class AbstractStatsFormatter implements StatsFormatter {

    protected static final String NEW_PARAGRAPH = System.lineSeparator() + System.lineSeparator();
    protected static final String NEW_LINE = System.lineSeparator();

    protected AbstractStatsFormatter() {}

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

    protected abstract void appendHeader(StringBuilder sb, OutputContext context);

    protected abstract void appendFilesSection(StringBuilder sb, OutputContext context);

    protected abstract void appendSummarySection(StringBuilder sb, OutputContext context);

    protected abstract void appendResponseSizeSection(StringBuilder sb, OutputContext context);

    protected abstract void appendResourcesSection(StringBuilder sb, OutputContext context);

    protected abstract void appendResponseCodesSection(StringBuilder sb, OutputContext context);

    protected abstract void appendRequestsPerDateSection(StringBuilder sb, OutputContext context);

    protected abstract void appendUniqueProtocolsSection(StringBuilder sb, OutputContext context);

    public static String buildPeriodLine(LocalDate from, LocalDate to) {
        if (from == null && to == null) {
            return "_Period: not specified (all records used)_";
        }
        if (from != null && to != null) {
            return "_Period: from %s to %s_".formatted(formatDate(from), formatDate(to));
        }
        if (from != null) {
            return "_Period: from %s_".formatted(formatDate(from));
        }
        return "_Period: until %s_".formatted(formatDate(to));
    }

    public static String formatDouble(double value) {
        return String.format("%.2f", value);
    }

    public static String formatDate(LocalDate date) {
        return DateTimeFormats.ISO_LOCAL_DATE_FORMATTER.format(date);
    }
}
