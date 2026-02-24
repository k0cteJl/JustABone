package ru.k0cteJl.lexer;

import java.util.Objects;

public final class Token {
    private Type type;
    private String value;
    private int line;

    public Token(Type type, String value, int line) {
        this.type = type;
        this.value = value;
        this.line = line;
    }

    public enum Type {
        SPECIAL,
        IDENTIFIER,
        NUMBER,
        STRING,
        OPERATOR,
        PUNCTUATOR,
        EOF
    }

    @Override
    public String toString() {
        return String.format("Token{type=%s, value='%s'}",
                type, value);
    }

    public Type getType() {
        return type;
    }

    public String getValue() {
        return value;
    }

    public int getLine() {
        return line;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public void setLine(int line) {
        this.line = line;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Token token = (Token) o;
        return line == token.line && type == token.type && Objects.equals(value, token.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, value, line);
    }

}