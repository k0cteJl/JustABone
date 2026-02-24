package ru.k0cteJl.api;


import ru.k0cteJl.node.Node;
import ru.k0cteJl.node.ParameterNode;

import java.util.List;

@FunctionalInterface
public interface ParameterizedNodeFunction extends JABFunction {

    /**
     * @param parameters Список параметров.
     * @return Node
     */
    Node invoke(List<ParameterNode> parameters);

}
