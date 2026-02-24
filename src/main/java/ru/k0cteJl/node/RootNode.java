package ru.k0cteJl.node;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Главная нода. Содержащая все события.
 * <code>RootNode</code> и есть ваш /dev мир.
 */
public record RootNode(List<EventNode> nodes) implements Node {

    public RootNode() {
        this(new ArrayList<>());
    }

    /**
     * Добавление нового события.
     *
     * @param node Нода события
     */
    public void add(EventNode node) {
        nodes.add(node);
    }

    /**
     * Добавление нового события.
     *
     * @param rootNode Нода события
     */
    public void merge(RootNode rootNode) {
        rootNode.nodes().forEach(this::add);
    }

    @Override
    public String toString() {
        return "RootNode{" +
                "nodes=" + nodes +
                '}';
    }

    @Override
    public JsonElement getJson() {
        JsonObject json = new JsonObject();
        JsonArray handlers = new JsonArray(nodes.size());
        nodes.forEach(node -> handlers.add(node.getJson()));
        json.add("handlers", handlers);
        return json;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (RootNode) obj;
        return Objects.equals(this.nodes, that.nodes);
    }

}
