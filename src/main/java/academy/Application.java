package academy;

import academy.cli.converters.Iso8601DateConverter;
import academy.cli.converters.OutputFilePathConverter;
import academy.common.exceptions.DateException;
import academy.common.exceptions.FileTypeException;
import academy.common.exceptions.LocalFileException;
import academy.common.exceptions.RemoteFileException;
import academy.io.input.date.DateValidator;
import academy.io.input.path.InputFilePathsValidator;
import academy.io.input.path.LocalFilePathValidator;
import academy.io.input.source.LogSource;
import academy.io.input.source.LogSourceParser;
import academy.io.output.service.WriterService;
import academy.models.context.OutputContext;
import academy.models.files.OutputLocalFileExtension;
import academy.models.logs.NginxLog;
import academy.models.statistics.TotalStats;
import academy.nginx.parser.NginxLogsParser;
import academy.statistics.StatsCalculator;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(
        name = "nginx-log-analyzer",
        version = "nginx-log-analyzer 1.0",
        mixinStandardHelpOptions = true,
        description = "Analyze NGINX access logs and output aggregated statistics")
public class Application implements Runnable {
    @Option(
            names = {"--path", "-p"},
            description = "File paths for read logs",
            arity = "1..*",
            required = true)
    private List<String> paths;

    @Option(
            names = "--from",
            description = "Start date (inclusive) in ISO-8601 format, for example: 2025-11-19",
            converter = Iso8601DateConverter.class)
    private LocalDate from;

    @Option(
            names = "--to",
            description = "Ending date (inclusive) in ISO-8601 format, for example: 2025-11-20",
            converter = Iso8601DateConverter.class)
    private LocalDate to;

    @Option(
            names = {"--format", "-f"},
            required = true,
            description = "Output file format (JSON/MARKDOWN/ADOC)")
    private OutputLocalFileExtension outputFormat;

    @Option(
            names = {"--output", "-o"},
            required = true,
            description = "Output file for statistics",
            converter = OutputFilePathConverter.class)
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
                    || cause instanceof FileTypeException
                    || cause instanceof DateException) {
                return PROGRAM_USAGE_ERROR_CODE;
            }

            return UNEXPECTED_ERROR_CODE;
        });
    }

    @Override
    public void run() {
        InputFilePathsValidator.validatePaths(paths);
        DateValidator.validateDateRange(from, to);
        LocalFilePathValidator.validateOutputFileExtension(outputFile, outputFormat);

        LogSourceParser logSourceParser = new LogSourceParser();
        List<LogSource> logSources = logSourceParser.parse(paths);

        NginxLogsParser nginxLogsParser = new NginxLogsParser();
        StatsCalculator nginxStatsCalculator = new StatsCalculator();
        TotalStats totalNginxStats;

        try (Stream<NginxLog> logs = nginxLogsParser.parse(logSources, from, to)) {
            totalNginxStats = nginxStatsCalculator.calculate(logs);
        }

        WriterService writerService = new WriterService();
        OutputContext outputContext = new OutputContext(logSources, totalNginxStats, from, to);
        writerService.write(outputFormat, outputContext, outputFile);
    }
}
