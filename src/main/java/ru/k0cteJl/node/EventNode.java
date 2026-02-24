package ru.k0cteJl.node;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Нода события. Выполняет операции при выполнении определённых условий.
 */
public class EventNode implements Node {

    private final String event;
    private final List<OperationNode> operations;
    private int position = 0;

    public EventNode(String event, List<OperationNode> operations) {
        this.event = event;
        this.operations = operations;
    }

    public EventNode(String event) {
        this.event = event;
        this.operations = new ArrayList<>();
    }

    /**
     * Добавление новой операции.
     * @param operationNode Операция
     */
    public void addOperation(OperationNode operationNode) {
        operations.add(operationNode);
    }

    public void setPosition(int position) {
        this.position = position;
    }

    @Override
    public String toString() {
        return "EventNode{" +
                "event='" + event + '\'' +
                ", operations=" + operations +
                '}';
    }

    @Override
    public JsonElement getJson() {
        JsonObject json = new JsonObject();
        json.addProperty("type", "event");
        json.addProperty("position", position);
        json.addProperty("event", event);

        JsonArray array = new JsonArray();
        operations.forEach(node -> array.add(node.getJson()));

        json.add("operations", array);
        return json;
    }
}
