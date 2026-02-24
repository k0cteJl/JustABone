package ru.k0cteJl.node.value.exception;

public class InvalidValueFound extends RuntimeException {
    public InvalidValueFound(String expected, String got) {
        super("Найдено несоответствующее ожиданию значение! Ожидалось: '" + expected + "' Получено: '" + got + "'");
    }
}
