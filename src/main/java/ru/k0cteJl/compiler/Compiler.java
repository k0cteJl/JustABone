package ru.k0cteJl.compiler;

import ru.k0cteJl.JustABone;
import ru.k0cteJl.api.JABFunction;
import ru.k0cteJl.api.NodeFunction;
import ru.k0cteJl.api.ParameterizedNodeFunction;
import ru.k0cteJl.api.formatter.Formatter;
import ru.k0cteJl.api.formatter.FormatterPlugin;
import ru.k0cteJl.lexer.Token;
import ru.k0cteJl.node.*;
import ru.k0cteJl.node.value.*;
import ru.k0cteJl.node.value.exception.InvalidMapUsageException;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Compiler {

    private final Map<String, RootNode> imports = new HashMap<>();

    private final List<Token> source;
    private int position = 0;

    public Compiler(List<Token> source) {
        this.source = source;
    }

    public RootNode compile() {
        RootNode root = new RootNode();

        for (FormatterPlugin plugin : JustABone.getPluginsByPriority(false)) {
            Formatter formatter = plugin.getFormatter();
            if (formatter != null) {
                List<Token> tokenList = formatter.formatTokens(source);
                if (tokenList != null) {
                    source.clear();
                    source.addAll(tokenList);
                }

                RootNode rootNode = formatter.formatRootNode(source);
                if (rootNode != null) {
                    imports.put(formatter.toString(), rootNode);
                }
            }
        }

        do {
            Token current = get(position);
            switch (current.getValue()) {
                case "event" -> {
                    if (!get(position + 1).getValue().equals("::")) {
                        StringBuilder builder = new StringBuilder();
                        Token token;
                        int i = 0;
                        do {
                            token = source.get(position + i);
                            builder.append(token.getValue());
                            i++;
                        } while (token.getLine() == current.getLine());

                        throw new InvalidTokenException(builder.append("...").toString(), get(position).getLine());
                    }

                    Token id = get(position + 2);

                    int leftBracketIndex = position + 3;
                    int rightBracketIndex = findBracket(leftBracketIndex, "{", "}"); // от { включая


                    EventNode eventNode = collectEventNode(id, leftBracketIndex + 1, rightBracketIndex - 1);
                    root.add(eventNode);

                    position = rightBracketIndex;
                }
                case "require" -> {
                    position++;
                    String type = get(position).getValue();
                    if (type.equals("$")) {
                        position++;
                        String request = get(position).getValue();

                        if (!JustABone.isPluginLoaded(request)) {
                            throw new NoPluginFound(request);
                        }
                    }
                }
                case "import" -> {
                    position++;
                    String fileName = get(position).getValue();

                    if (!imports.containsKey(fileName)) {
                        try {
                            File file = new File(JustABone.JAR_DIR, fileName);
                            String content = Files.readString(file.toPath());

                            RootNode rootNode = JustABone.compile(content);
                            imports.put(fileName, rootNode);
                        } catch (Exception e) {
                            JustABone.LOGGER.logError("Не удалось импортировать файл '" + fileName + "'");
                            JustABone.LOGGER.logInfo(e.getMessage());
                        }
                    }
                }
            }

            position++;
        } while (position < source.size());

        imports.forEach((_, rootNode) -> {
            root.merge(rootNode);
        });

        return root;
    }

    private EventNode collectEventNode(Token id, int start, int end) {
        EventNode event = new EventNode(id.getValue());

        List<OperationNode> operationNodes = collectOperations(start, end);
        operationNodes.forEach(event::addOperation);

        return event;
    }

    private List<OperationNode> collectOperations(int start, int end) {
        List<OperationNode> operationNodes = new ArrayList<>();

        for (int i = start; i < end; i++) {
            Token token = get(i);
            if (token.getValue().equals("action")) {
                if (!get(i + 1).getValue().equals("::")) {
                    StringBuilder builder = new StringBuilder();
                    List<Token> errorCode = source.subList(start, end >= source.size() ? end : end + 1);
                    errorCode.forEach(t -> builder.append(t.getValue()));
                    throw new InvalidTokenException(builder.toString(), token.getLine());
                }
                i += 2;
                String operationId = get(i).getValue();

                OperationNode operation = new OperationNode(operationId, null);

                String bracket = get(i + 1).getValue();

                if (bracket.equals("(")) {
                    int rightBracketPosition = findBracket(i + 1, "(", ")");
                    List<ParameterNode> valueNodes = collectParameterNodes(i + 2, rightBracketPosition - 1);
                    valueNodes.forEach(operation::addValue);
                    i = rightBracketPosition;

                    bracket = get(i + 1).getValue();
                    if (bracket.equals("{")) {
                        rightBracketPosition = findBracket(i + 1, "{", "}");
                        List<OperationNode> operations = collectOperations(i + 2, rightBracketPosition - 1);
                        operations.forEach(operation::addOperation);
                        i = rightBracketPosition;
                    }
                }

                operationNodes.add(operation);
            } else {
                for (FormatterPlugin plugin : JustABone.getPluginsByPriority(false)) {
                    Formatter formatter = plugin.getFormatter();
                    if (formatter != null) {
                        OperationNode operationNode = formatter.formatOperationNode(source.subList(i, end));

                        if (operationNode != null) {
                            operationNodes.add(operationNode);
                        }
                    }
                }

                i++;
            }
        }

        return operationNodes;
    }

    private List<ValueNode> collectValueNodes(int start, int end) {
        List<ValueNode> nodes = new ArrayList<>();

        int found = find(",", start, end);
        while (found != -1) {
            ValueNode value = collectValueNode(start, found - 1);
            nodes.add(value);

            start = found + 1;
            found = find(",", start, end);
        }

        ValueNode value = collectValueNode(start, end);
        nodes.add(value);

        return nodes;
    }

    private ValueNode collectValueNode(int start, int end) {
        Token first = get(start);
        Token last = get(end);

        if (start == end) {
            if (first.getType().equals(Token.Type.STRING)) {
                return new StringNode(first.getValue());
            } else if (first.getType().equals(Token.Type.NUMBER)) {
                return new NumberNode(Integer.parseInt(first.getValue()));
            }
        }

        switch (first.getValue()) {
            case "enum" -> {
                return new EnumNode(last.getValue());
            }
            case "[" -> {
                ArrayNode array = new ArrayNode();

                List<ValueNode> valueNodes = collectValueNodes(start + 1, end - 1);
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
                            processMapPair(map, pairStart, pos - 1);
                            pairStart = pos + 1;
                        } else {
                            if (pairStart <= pos - 1) {
                                processMapPair(map, pairStart, pos - 1);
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
                        collectValueNodes(start + 2, end - 1) : new ArrayList<>();
                Node node = nodeFunction.invoke(parameters);

                if (node instanceof ValueNode valueNode) {
                    return valueNode;
                }
            } else if (function instanceof ParameterizedNodeFunction nodeFunction) {
                List<ParameterNode> parameters = (end - start) > 2 ?
                        collectParameterNodes(start + 2, end - 1) : new ArrayList<>();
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
        List<Token> errorCode = source.subList(start, end >= source.size() ? end : end + 1);
        errorCode.forEach(t -> builder.append(t.getValue()));
        throw new InvalidTokenException(builder.toString(), get(start).getLine());
    }

    private void processMapPair(MapNode map, int pairStart, int pairEnd) {
        if (pairStart > pairEnd) return;

        int operatorPos = findAssignmentOperator(pairStart, pairEnd);

        if (operatorPos == -1) {
            throw new InvalidMapUsageException("Missing '=' in map pair at line " + get(pairStart).getLine());
        }

        ValueNode key = collectValueNode(pairStart, operatorPos - 1);

        ValueNode value = collectValueNode(operatorPos + 1, pairEnd);

        map.add(key, value);
    }

    private int findAssignmentOperator(int start, int end) {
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

    private List<ParameterNode> collectParameterNodes(int start, int end) {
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
                    collectValueNode(valueStart, valueEnd)
            ));

            currentPos = valueEnd + 1;

            if (currentPos < end && get(currentPos).getValue().equals(",")) {
                currentPos++;
            }
        }

        return parameterNodes;
    }

    private int findValueEnd(int start, int end) {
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

    private int findBracket(int from, String opening, String closing) {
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

    private int find(Token.Type type, int start, int end) {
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

    private int find(String val, int start, int end) {
        int depth = 0;

        for (int i = start; i <= end; i++) {
            String value = get(i).getValue();

            if (value.equals("{") || value.equals("[") || value.equals("(")) {
                depth++;
            } else if (value.equals("}") || value.equals("]") || value.equals(")")) {
                depth--;
            } else if (value.equals(val) && depth == 0) {
                return i;
            }
        }

        return -1;
    }

    private Token get(int at) {
        return at < source.size() ? source.get(at) : source.getLast();
    }

    private List<Token> sub(int start, int end) {
        return source.subList(start, Math.max(end, source.size() - 1));
    }
}
