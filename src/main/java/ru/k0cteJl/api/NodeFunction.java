package ru.k0cteJl.api;

import ru.k0cteJl.node.Node;
import ru.k0cteJl.node.value.ValueNode;

import java.util.List;

@FunctionalInterface
public interface NodeFunction extends JABFunction {

    /**
     * @param parameters Список параметров.
     * @return Node
     */
    Node invoke(List<ValueNode> parameters);

}