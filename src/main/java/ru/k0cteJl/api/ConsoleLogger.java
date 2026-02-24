package ru.k0cteJl.api;

import ru.k0cteJl.api.formatter.FormatterPlugin;

public class ConsoleLogger {
    public static final String ANSI_RED_BACKGROUND = "\u001B[41m";
    public static final String ANSI_YELLOW_BACKGROUND = "\u001B[43m";
    public static final String ANSI_RESET = "\u001B[0m";

    private final String name;

    public ConsoleLogger(String name) {
        this.name = name;
    }

    public ConsoleLogger(FormatterPlugin plugin) {
        this.name = plugin.getId();
    }

    public void logInfo(String message, Object... args) {
        System.out.printf("[" + name + "-INFO] " + message + "%n", args);
    }

    public void logWarning(String message, Object... args) {
        System.out.printf(ANSI_YELLOW_BACKGROUND + "[" + name + "-WARN] " + message + "%n" + ANSI_RESET, args);
    }

    public void logError(String message, Object... args) {
        System.out.printf(ANSI_RED_BACKGROUND + "[" + name + "-ERROR] " + message + "%n" + ANSI_RESET, args);
    }
}
