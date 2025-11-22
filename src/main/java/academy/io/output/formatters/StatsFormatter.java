package academy.io.output.formatters;

import academy.models.context.OutputContext;
import java.io.IOException;

public interface StatsFormatter {
    String format(OutputContext context) throws IOException;
}
