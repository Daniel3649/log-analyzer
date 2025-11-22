package academy;

import academy.exceptions.DateException;
import academy.exceptions.LocalFileException;
import academy.exceptions.PathTypeException;
import academy.exceptions.RemoteFileException;
import academy.logsource.parser.LogSourceParser;
import academy.logsource.sources.LogSource;
import academy.nginx.models.NginxLog;
import academy.nginx.parser.NginxLogsParser;
import academy.nginx.statistics.NginxStatsCalculator;
import academy.nginx.statistics.models.TotalNginxStats;
import academy.output.OutputContext;
import academy.output.OutputFileExtension;
import academy.output.service.WriterService;
import academy.picocli.converters.Iso8601DateConverter;
import academy.picocli.converters.OutputFileConverter;
import academy.picocli.validators.PathArgumentValidator;
import academy.validators.DateValidator;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.stream.Stream;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "Application Example", version = "Example 1.0", mixinStandardHelpOptions = true)
public class Application implements Callable<Void> {
    @Option(
            names = {"--path", "-p"},
            description = "File paths for read logs",
            arity = "1..*",
            converter = PathArgumentValidator.class,
            required = true)
    public List<String> paths;

    @Option(
            names = "--from",
            required = true,
            description = "Start date/time (inclusive) in ISO-8601 format, for example: 2025-11-19",
            converter = Iso8601DateConverter.class)
    private LocalDate from;

    @Option(
            names = "--to",
            required = true,
            description = "Ending date/time (inclusive) in ISO-8601 format, for example: 2025-11-20",
            converter = Iso8601DateConverter.class)
    private LocalDate to;

    @Option(
            names = {"--format", "-f"},
            required = true,
            description = "Output file format (JSON/MARKDOWN/ADOC)")
    private OutputFileExtension outputFormat;

    @Option(
            names = {"--output", "-o"},
            required = true,
            description = "output file for statistics",
            converter = OutputFileConverter.class)
    private Path outputFile;

    private static final int UNEXPECTED_ERROR_CODE = 1;
    private static final int PROGRAM_USAGE_ERROR_CODE = 2;

    public static void main(String[] args) {
        CommandLine cmd = new CommandLine(new Application());
        cmd.setCaseInsensitiveEnumValuesAllowed(true);
        setParameterExceptionHandler(cmd);
        setExecutionExceptionHandler(cmd);
        int exitCode = cmd.execute(args);
        System.exit(exitCode);
    }

    private static void setParameterExceptionHandler(CommandLine cmd) {
        cmd.setParameterExceptionHandler((ex, argv) -> {
            ex.getCommandLine().getErr().println(ex.getMessage());
            return ex.getCommandLine().getCommandSpec().exitCodeOnInvalidInput();
        });
    }

    private static void setExecutionExceptionHandler(CommandLine cmd) {
        cmd.setExecutionExceptionHandler((ex, commandLine, parseResult) -> {
            Throwable cause = ex.getCause();
            if (cause == null) {
                cause = ex;
            }

            commandLine.getErr().println(cause.getMessage());
            if (cause instanceof LocalFileException
                    || cause instanceof RemoteFileException
                    || cause instanceof PathTypeException
                    || cause instanceof DateException) {
                return PROGRAM_USAGE_ERROR_CODE;
            }

            return UNEXPECTED_ERROR_CODE;
        });
    }

    @Override
    public Void call() throws Exception {
        DateValidator.validateDateRange(from, to);

        LogSourceParser logSourceParser = new LogSourceParser();
        List<LogSource> logSources = logSourceParser.parse(paths);

        NginxLogsParser nginxLogsParser = new NginxLogsParser();
        Stream<NginxLog> logs = nginxLogsParser.parse(logSources, from, to);

        NginxStatsCalculator nginxStatsCalculator = new NginxStatsCalculator();
        TotalNginxStats totalNginxStats = nginxStatsCalculator.calculate(logs);

        WriterService writerService = new WriterService();
        OutputContext outputContext = new OutputContext(logSources, totalNginxStats, from, to);
        writerService.write(outputFormat, outputContext, outputFile);

        return null;
    }
}
