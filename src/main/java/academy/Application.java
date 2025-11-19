package academy;

import academy.exceptions.FileFormatException;
import academy.logsource.parser.LogSourceParser;
import academy.logsource.sources.LogSource;
import academy.picocli.validators.PathArgumentValidator;
import picocli.CommandLine;
import picocli.CommandLine.Option;
import picocli.CommandLine.Command;
import java.io.IOException;
import java.util.List;

@Command(name = "Application Example",
    version = "Example 1.0",
    mixinStandardHelpOptions = true)
public class Application implements Runnable {
    @Option(
        names = {"--path", "-p"},
        description = "File paths for read logs",
        arity = "1..*",
        converter = PathArgumentValidator.class,
        required = true
    )
    public List<String> paths;

    private static final int UNEXPECTED_ERROR_CODE = 1;
    private static final int PROGRAM_USAGE_ERROR_CODE = 2;

    public static void main(String[] args) {
        CommandLine cmd = new CommandLine(new Application());
        setExecutionExceptionHandler(cmd);
        int exitCode = cmd.execute(args);
        System.exit(exitCode);
    }

    private static void setExecutionExceptionHandler(CommandLine cmd) {
        cmd.setExecutionExceptionHandler(
            (ex, commandLine, parseResult) -> {
                Throwable cause = ex.getCause();

                if (cause instanceof IllegalArgumentException ||
                    cause instanceof IOException ||
                    cause instanceof FileFormatException) {
                    commandLine.getErr().println(cause.getMessage());
                    return PROGRAM_USAGE_ERROR_CODE;
                }

                return UNEXPECTED_ERROR_CODE;
            });
    }

    @Override
    public void run() {
        try {
            LogSourceParser logSourceParser = new LogSourceParser();
            List<LogSource> logSources = logSourceParser.parse(paths);

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

    }

}
