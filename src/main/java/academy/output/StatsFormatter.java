package academy.output;

import java.io.IOException;

public interface StatsFormatter {
    String format(OutputContext context) throws IOException;
}
