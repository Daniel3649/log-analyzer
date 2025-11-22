package academy.output;

import academy.logsource.sources.LogSource;
import academy.nginx.statistics.models.TotalNginxStats;
import java.time.LocalDate;
import java.util.List;

public record OutputContext(List<LogSource> files,
                            TotalNginxStats totalNginxStats,
                            LocalDate from,
                            LocalDate to) {
}
