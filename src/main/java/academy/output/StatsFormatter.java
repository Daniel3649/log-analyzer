package academy.output;

import com.fasterxml.jackson.core.JsonProcessingException;
import java.io.IOException;

public interface StatsFormatter {
    String format(OutputContext context) throws IOException;
}
