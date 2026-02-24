package ru.k0cteJl.api.formatter;

import ru.k0cteJl.JustABone;
import ru.k0cteJl.api.JABFunction;
import ru.k0cteJl.api.NodeFunction;
import ru.k0cteJl.api.ParameterizedNodeFunction;
import ru.k0cteJl.compiler.InvalidTokenException;
import ru.k0cteJl.lexer.Token;
import ru.k0cteJl.node.Node;
import ru.k0cteJl.node.ParameterNode;
import ru.k0cteJl.node.value.*;
import ru.k0cteJl.node.value.exception.InvalidMapUsageException;

import java.util.ArrayList;
import java.util.List;

public abstract class FormatterBase implements Formatter {

    protected List<Token> source;

    public void setSource(List<Token> source) {
        this.source = source;
    }

    public FormatterBase() {
        this.source = new ArrayList<>();
    }

    public FormatterBase(List<Token> source) {
        this.source = source;
    }

    protected List<ValueNode> collectValueNodes(List<Token> tokenList) {
        List<ValueNode> nodes = new ArrayList<>();

        int found = find(",", tokenList.subList(0, tokenList.size())), start = 0;
        while (found != -1) {
            ValueNode value = collectValueNode(tokenList.subList(start, found - 1));
            nodes.add(value);

            start = found + 1;
            found = find(",", tokenList.subList(start, tokenList.size()));
        }

        ValueNode value = collectValueNode(tokenList.subList(start, tokenList.size() - 1));
        nodes.add(value);

        return nodes;
    }

    protected ValueNode collectValueNode(List<Token> tokenList) {
        Token first = tokenList.getFirst();
        Token last = tokenList.getLast();

        int start = 0, end = tokenList.size() - 1;

        switch (first.getType()) {
            case Token.Type.NUMBER -> {
                return new NumberNode(Integer.parseInt(first.getValue()));
            }
            case Token.Type.STRING -> {
                return new StringNode(first.getValue());
            }
        }

        switch (first.getValue()) {
            case "enum" -> {
                return new EnumNode(last.getValue());
            }
            case "[" -> {
                ArrayNode array = new ArrayNode();

                List<ValueNode> valueNodes = collectValueNodes(tokenList.subList(start + 1, end - 1));
                valueNodes.forEach(array::add);

                return array;
            }
            case "{" -> {
                MapNode map = new MapNode();

                if (start + 1 >= end) {
                    return map;
                }

                int pos = start + 1;
                int pairStart = pos;
                int bracketDepth = 1;

                while (pos <= end) {
                    Token token = get(pos);
                    String value = token.getValue();

                    if (value.equals("{") || value.equals("[") || value.equals("(")) {
                        bracketDepth++;
                    } else if (value.equals("}") || value.equals("]") || value.equals(")")) {
                        bracketDepth--;
                    }

                    if ((value.equals(",") && bracketDepth == 1) || (value.equals("}") && bracketDepth == 0)) {
                        if (value.equals(",")) {
                            processMapPair(map, tokenList.subList(pairStart, pos - 1));
                            pairStart = pos + 1;
                        } else {
                            if (pairStart <= pos - 1) {
                                processMapPair(map, tokenList.subList(pairStart, pos - 1));
                            }
                        }
                    }

                    pos++;
                }

                return map;
            }
            case "r", "l", "g", "s" -> {
                String name = last.getValue();
                char scope = first.getValue().charAt(0);

                return new VariableNode(name, scope);
            }
        }

        String keyword = first.getValue();
        if (JustABone.isFunctionExists(keyword)) {
            JABFunction function = JustABone.getFunction(keyword);

            if (function instanceof NodeFunction nodeFunction) {
                List<ValueNode> parameters = (end - start) > 2 ?
                        collectValueNodes(tokenList.subList(start + 2, end - 1)) : new ArrayList<>();
                Node node = nodeFunction.invoke(parameters);

                if (node instanceof ValueNode valueNode) {
                    return valueNode;
                }
            } else if (function instanceof ParameterizedNodeFunction nodeFunction) {
                List<ParameterNode> parameters = (end - start) > 2 ?
                        collectParameterNodes(tokenList.subList(start + 2, end - 1)) : new ArrayList<>();
                Node node = nodeFunction.invoke(parameters);

                if (node instanceof ValueNode valueNode) {
                    return valueNode;
                }
            }
        }

        for (FormatterPlugin plugin : JustABone.getPluginsByPriority(false)) {
            Formatter formatter = plugin.getFormatter();
            if (formatter != null) {
                ValueNode node = formatter.formatValue(sub(start, end));
                if (node != null) {
                    return node;
                }
            }
        }

        StringBuilder builder = new StringBuilder();
        tokenList.forEach(t -> builder.append(t.getValue()));
        throw new InvalidTokenException(builder.toString(), get(start).getLine());
    }

    protected void processMapPair(MapNode map, List<Token> tokenList) {
        int start = 0, end = tokenList.size() - 1;
        if (start > end) return;

        int operatorPos = findAssignmentOperator(start, end);

        if (operatorPos == -1) {
            throw new InvalidMapUsageException("Не найден символ '=' на строке " + get(start).getLine());
        }

        ValueNode key = collectValueNode(tokenList.subList(start, operatorPos - 1));

        ValueNode value = collectValueNode(tokenList.subList(operatorPos + 1, end));

        map.add(key, value);
    }

    protected int findAssignmentOperator(int start, int end) {
        int bracketDepth = 0;

        for (int i = start; i <= end; i++) {
            Token token = get(i);
            String value = token.getValue();

            if (value.equals("{") || value.equals("[") || value.equals("(")) {
                bracketDepth++;
            } else if (value.equals("}") || value.equals("]") || value.equals(")")) {
                bracketDepth--;
            }

            if (value.equals("=") && bracketDepth == 0) {
                return i;
            }
        }

        return -1;
    }

    protected List<ParameterNode> collectParameterNodes(List<Token> tokenList) {
        int start = 0, end = tokenList.size() - 1;

        List<ParameterNode> parameterNodes = new ArrayList<>();
        int currentPos = start;

        while (currentPos < end) {
            Token parameterName = get(currentPos);
            if (parameterName.getType() != Token.Type.IDENTIFIER) {
                return parameterNodes;
            }

            int valueStart = currentPos + 2;
            int valueEnd = findValueEnd(valueStart, end);

            parameterNodes.add(new ParameterNode(
                    parameterName.getValue(),
                    collectValueNode(tokenList.subList(valueStart, valueEnd))
            ));

            currentPos = valueEnd + 1;

            if (currentPos < end && get(currentPos).getValue().equals(",")) {
                currentPos++;
            }
        }

        return parameterNodes;
    }

    protected int findValueEnd(int start, int end) {
        int depth = 0;
        for (int i = start; i <= end; i++) {
            Token token = get(i);
            String value = token.getValue();

            if (value.equals("{") || value.equals("[") || value.equals("(")) {
                depth++;
            } else if (value.equals("}") || value.equals("]") || value.equals(")")) {
                depth--;
            } else if (value.equals(",") && depth == 0) {
                return i - 1;
            }
        }
        return end;
    }

    protected int findBracket(int from, String opening, String closing) {
        int enclosure = 0;

        do {
            if (get(from).getValue().equals(opening)) {
                enclosure++;
            }
            if (get(from).getValue().equals(closing)) {
                enclosure--;
                if (enclosure == 0) {
                    return from;
                }
            }

            from++;
        } while (get(from) != source.getLast());

        return -1;
    }

    protected int find(Token.Type type, List<Token> tokenList) {
        int start = 0, end = tokenList.size() - 1;
        int depth = 0;

        for (int i = start; i <= end; i++) {
            Token.Type type1 = get(i).getType();
            String value = get(i).getValue();

            if (value.equals("{") || value.equals("[") || value.equals("(")) {
                depth++;
            } else if (value.equals("}") || value.equals("]") || value.equals(")")) {
                depth--;
            } else if (type1.equals(type) && depth == 0) {
                return i;
            }
        }

        return -1;
    }

    protected int find(String target, List<Token> tokenList) {
        int start = 0, end = tokenList.size() - 1;
        int depth = 0;

        for (int i = start; i <= end; i++) {
            String value = get(i).getValue();

            if (value.equals("{") || value.equals("[") || value.equals("(")) {
                depth++;
            } else if (value.equals("}") || value.equals("]") || value.equals(")")) {
                depth--;
            } else if (value.equals(target) && depth == 0) {
                return i;
            }
        }

        return -1;
    }

    protected Token get(int at) {
        return at < source.size() ? source.get(at) : source.getLast();
    }

    protected List<Token> sub(int start, int end) {
        return source.subList(start, Math.max(end, source.size() - 1));
    }

}
