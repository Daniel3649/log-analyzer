package academy.logger;

import java.time.LocalDate;

public final class MessageLogFormatter {
    private MessageLogFormatter() {}

    public static String getDateInterval(LocalDate from, LocalDate to) {
        if (from != null && to != null) {
            return "from " + from + " to " + to;
        }
        if (from != null) {
            return "from " + from;
        }
        if (to != null) {
            return "to " + to;
        }
        return "";
    }
}
