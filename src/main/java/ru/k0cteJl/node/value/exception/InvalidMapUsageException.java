package ru.k0cteJl.node.value.exception;

public class InvalidMapUsageException extends RuntimeException {
    public InvalidMapUsageException(String message) {
        super("Найдена ошибка в создании словаря! " + message);
    }
}
