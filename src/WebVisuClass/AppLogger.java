package WebVisuClass;

import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.LogRecord;

public final class AppLogger {

    private static final Logger LOGGER =
            Logger.getLogger("WebVisu");

    private AppLogger() {
        // Utility class
    }
    
    public static void setLevel(Level level) {
       LOGGER.setLevel(level);
    }

    public static void log(Level level, String message, Object... params) {

         // Check logging level BEFORE generating the stack trace
        if (!LOGGER.isLoggable(level)) {
            return;
        }

        StackTraceElement caller = getCaller();

        LogRecord record = new LogRecord(
                level,
                "[" + caller.getFileName() + ":"
                    + caller.getLineNumber() + "] " + message
        );

        record.setParameters(params);
        record.setSourceClassName(caller.getClassName());
        record.setSourceMethodName(caller.getMethodName());
        record.setLoggerName(LOGGER.getName());

        LOGGER.log(record);
    }

    private static StackTraceElement getCaller() {

        StackTraceElement[] stack =
                Thread.currentThread().getStackTrace();

        for (StackTraceElement element : stack) {

            if (!element.getClassName().equals(
                    AppLogger.class.getName())
                && !element.getClassName().equals(
                    Thread.class.getName())) {

                return element;
            }
        }

        return stack[stack.length - 1];
    }

    public static void fine(String message, Object... params) {
        log(Level.FINE, message, params);
    }

    public static void info(String message, Object... params) {
        log(Level.INFO, message, params);
    }

    public static void warning(String message, Object... params) {
        log(Level.WARNING, message, params);
    }

    public static void severe(String message, Object... params) {
        log(Level.SEVERE, message, params);
    }
}