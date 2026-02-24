package ru.k0cteJl.compiler;

public class InvalidTokenException extends RuntimeException {
    public InvalidTokenException(String code, int line) {
        super(String.format("Найден неправильный токен.\n%s\n^^^ - Строка: %s", code, ++line));
    }
}
