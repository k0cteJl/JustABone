package ru.k0cteJl.compiler;

public class NoPluginFound extends RuntimeException {
    public NoPluginFound(String message) {
        super("Плагин " + message + " не найден!");
    }
}
