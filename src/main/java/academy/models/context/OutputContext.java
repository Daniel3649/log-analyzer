package academy.models.context;

import academy.io.input.source.LogSource;
import academy.models.statistics.TotalStats;
import java.time.LocalDate;
import java.util.List;

public record OutputContext(List<LogSource> files, TotalStats totalNginxStats, LocalDate from, LocalDate to) {}
