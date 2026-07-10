package com.orangehrm.automation.logger;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Thin static wrapper around Log4j2 so call sites write {@code Log.info("...")}
 * instead of repeating {@code LogManager.getLogger(ThisClass.class)} in every
 * file. The logger name still reflects the true caller class (via
 * {@link StackWalker}), not {@code Log} itself, so log output stays as useful
 * for filtering/searching as if each class had declared its own {@code Logger}.
 */
public final class Log {

    private static final StackWalker STACK_WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);

    private Log() {
    }

    public static void debug(String message, Object... args) {
        callerLogger().debug(message, args);
    }

    public static void info(String message, Object... args) {
        callerLogger().info(message, args);
    }

    public static void warn(String message, Object... args) {
        callerLogger().warn(message, args);
    }

    public static void error(String message, Object... args) {
        callerLogger().error(message, args);
    }

    public static void error(String message, Throwable throwable) {
        callerLogger().error(message, throwable);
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
