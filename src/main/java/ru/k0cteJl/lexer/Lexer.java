package ru.k0cteJl.lexer;

import ru.k0cteJl.JustABone;

import java.util.ArrayList;
import java.util.List;

public class Lexer {
    private final String source;

    private int position = 0;
    private int line = 0;

    public Lexer(String source) {
        this.source = source;
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();

        while (position < source.length()) {
            char current = source.charAt(position);

            if (Character.isWhitespace(current)) {
                consumeWhitespace();
                continue;
            }

            if (current == '/' && next() == '/') {
                consumeComment();
                continue;
            }

            if (Character.isLetter(current) || current == '_') {
                tokens.add(consumeIdentifier());
                continue;
            }

            if (Character.isDigit(current) ||
                    (current == '-' && isStartOfNumber())) {
                tokens.add(consumeNumber());
                continue;
            }

            if (current == '"' || current == '\'') {
                tokens.add(consumeString());
                continue;
            }

            tokens.add(consumeOperatorOrPunctuator());
        }

        tokens.add(new Token(Token.Type.EOF, "", line));
        return tokens;
    }

    private boolean isStartOfNumber() {
        if (source.charAt(position) != '-') return false;

        if (position == 0) return true;

        int prevPos = position - 1;
        while (prevPos >= 0 && Character.isWhitespace(source.charAt(prevPos))) {
            prevPos--;
        }

        if (prevPos < 0) return true;

        char prevChar = source.charAt(prevPos);

        return prevChar == '(' || prevChar == '[' || prevChar == '{' ||
                prevChar == '=' || prevChar == ',' || prevChar == ';' ||
                isOperator(prevChar);
    }

    private boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/' ||
                c == '%' || c == '^' || c == '&' || c == '|' ||
                c == '>' || c == '<' || c == '!' || c == '~';
    }

    private void consumeWhitespace() {
        while (position < source.length() &&
                Character.isWhitespace(source.charAt(position))) {
            if (source.charAt(position) == '\n') {
                line++;
            }

            position++;
        }
    }

    private Token consumeIdentifier() {
        int start = position;

        while (position < source.length() &&
                (Character.isLetterOrDigit(source.charAt(position)) ||
                        source.charAt(position) == '_')) {
            position++;
        }

        String value = source.substring(start, position);
        return new Token(JustABone.isSpecialKeyword(value) ? Token.Type.SPECIAL : Token.Type.IDENTIFIER, value, line);
    }

    private void consumeComment() {
        position++;

        do {
            position++;
        } while (position < source.length() && source.charAt(position) != '\n');
    }

    private Token consumeNumber() {
        int start = position;
        int startLine = line;
        boolean hasDecimalPoint = false;
        boolean isNegative = false;

        if (source.charAt(position) == '-') {
            isNegative = true;
            position++;
        }

        while (position < source.length()) {
            char c = source.charAt(position);

            if (Character.isDigit(c)) {
                position++;
            } else if (c == '.' && !hasDecimalPoint) {
                if (position + 1 < source.length() &&
                        Character.isDigit(source.charAt(position + 1))) {
                    hasDecimalPoint = true;
                    position++;
                } else {
                    break;
                }
            } else {
                break;
            }
        }

        String value = source.substring(start, position);

        if (position < source.length() && Character.isLetter(source.charAt(position))) {
            position = start;
            return consumeOperatorOrPunctuator();
        }

        return new Token(Token.Type.NUMBER, value, startLine);
    }

    private Token consumeString() {
        char quoteChar = source.charAt(position);

        position++;

        StringBuilder value = new StringBuilder();

        while (position < source.length() && source.charAt(position) != quoteChar) {
            char current = source.charAt(position);

            if (current == '\\') {
                position++;
                if (position < source.length()) {
                    char escaped = source.charAt(position);
                    switch (escaped) {
                        case 'n' -> value.append('\n');
                        case 't' -> value.append('\t');
                        case 'r' -> value.append('\r');
                        case '\\' -> value.append('\\');
                        case '\'' -> value.append('\'');
                        case '"' -> value.append('"');
                        default -> value.append(escaped);
                    }
                    position++;
                }
            } else {
                if (current == '\n') {
                    line++;
                }
                value.append(current);
                position++;
            }
        }

        if (position < source.length() && source.charAt(position) == quoteChar) {
            position++;
        }

        return new Token(Token.Type.STRING, value.toString(), line);
    }

    private Token consumeOperatorOrPunctuator() {
        char current = source.charAt(position);

        if (position + 1 < source.length()) {
            String twoChar = source.substring(position, position + 2);

            if (twoChar.equals("::")) {
                position += 2;
                return new Token(Token.Type.OPERATOR, twoChar, line);
            }

            switch (twoChar) {
                case ">=", "<=", "==", "!=", "+=", "-=", "*=", "/=" -> {
                    position += 2;
                    return new Token(Token.Type.OPERATOR, twoChar, line);
                }
            }
        }

        String singleChar = String.valueOf(current);
        Token.Type type = switch (current) {
            case '(', ')', '{', '}', '[', ']', ',', ';', ':', '.' -> Token.Type.PUNCTUATOR;
            default -> Token.Type.OPERATOR;
        };

        position++;
        return new Token(type, singleChar, line);
    }

    private char next() {
        return position + 1 < source.length() ? source.charAt(position + 1) : '\0';
    }

}