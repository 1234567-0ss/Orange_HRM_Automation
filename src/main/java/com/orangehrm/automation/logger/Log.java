package com.orangehrm.automation.logger;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * Thin static wrapper around Log4j2 so call sites write {@code Log.info("...")}
 * instead of repeating {@code LogManager.getLogger(ThisClass.class)} in every
 * file. The logger name still reflects the true caller class (via
 * {@link StackWalker}), not {@code Log} itself, so log output stays as useful
 * for filtering/searching as if each class had declared its own {@code Logger}.
 *
 * <p><b>Per-thread capture buffer:</b> {@link #startCapture()}/{@link #stopCapture()}
 * let {@code listeners.TestListener} (Phase 6) collect exactly the log lines
 * emitted during one test/scenario, for the GRC-style HTML report's expandable
 * per-row log panel — the same job Python's {@code Logger.start_test_capture()}/
 * {@code stop_test_capture()} does in the GRC project this report format is
 * ported from. Deliberately a plain {@code ThreadLocal<List<String>>} here
 * rather than a custom Log4j2 {@code Appender}/plugin, since every log call in
 * the framework already funnels through this one class.
 */
public final class Log {

    private static final StackWalker STACK_WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
    private static final ThreadLocal<List<String>> CAPTURE_BUFFER = new ThreadLocal<>();

    private Log() {
    }

    public static void debug(String message, Object... args) {
        callerLogger().debug(message, args);
        capture("DEBUG", message, args);
    }

    public static void info(String message, Object... args) {
        callerLogger().info(message, args);
        capture("INFO", message, args);
    }

    public static void warn(String message, Object... args) {
        callerLogger().warn(message, args);
        capture("WARN", message, args);
    }

    public static void error(String message, Object... args) {
        callerLogger().error(message, args);
        capture("ERROR", message, args);
    }

    public static void error(String message, Throwable throwable) {
        callerLogger().error(message, throwable);
        capture("ERROR", message + " - " + throwable, (Object[]) null);
    }

    /** Starts collecting formatted log lines on the current thread. Call at the start of a test/scenario. */
    public static void startCapture() {
        CAPTURE_BUFFER.set(new ArrayList<>());
    }

    /** @return every line logged on this thread since {@link #startCapture()}, then clears the buffer. */
    public static List<String> stopCapture() {
        List<String> lines = CAPTURE_BUFFER.get();
        CAPTURE_BUFFER.remove();
        return lines != null ? lines : List.of();
    }

    private static void capture(String level, String message, Object... args) {
        List<String> buffer = CAPTURE_BUFFER.get();
        if (buffer != null) {
            buffer.add("[" + level + "] " + format(message, args));
        }
    }

    private static String format(String message, Object... args) {
        if (args == null || args.length == 0) {
            return message;
        }
        StringBuilder rendered = new StringBuilder();
        int argIndex = 0;
        int i = 0;
        while (i < message.length()) {
            boolean isPlaceholder = i < message.length() - 1
                    && message.charAt(i) == '{' && message.charAt(i + 1) == '}'
                    && argIndex < args.length;
            if (isPlaceholder) {
                rendered.append(args[argIndex++]);
                i += 2;
            } else {
                rendered.append(message.charAt(i));
                i++;
            }
        }
        return rendered.toString();
    }

    /** Skips this method's own frame and {@code debug/info/warn/error}'s frame to find the real caller. */
    private static Logger callerLogger() {
        Class<?> caller = STACK_WALKER.walk(frames -> frames
                        .skip(2)
                        .findFirst()
                        .map(StackWalker.StackFrame::getDeclaringClass))
                .orElse(Log.class);
        return LogManager.getLogger(caller);
    }
}
