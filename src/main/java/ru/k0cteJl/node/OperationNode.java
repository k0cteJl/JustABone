package ru.k0cteJl.node;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Нода операции. Является инструкцией для сервера.
 * Хранит все значения по ключам.
 */
public class OperationNode implements Node {

    private final String action;
    private final String selection;
    private final List<ParameterNode> values;
    private final List<OperationNode> operations;

    public OperationNode(String action, String selection, List<ParameterNode> values, List<OperationNode> operations) {
        this.action = action;
        this.selection = selection;
        this.values = values;
        this.operations = operations;
    }

    public OperationNode(String action, String selection) {
        this.action = action;
        this.selection = selection;
        this.values = new ArrayList<>();
        this.operations = new ArrayList<>();
    }

    /**
     * Добавляет значение-параметр
     * @param value Нода параметр
     */
    public void addValue(ParameterNode value) {
        values.add(value);
    }

    public void addOperation(OperationNode operation) {
        operations.add(operation);
    }

    @Override
    public String toString() {
        return "OperationNode{" +
                "action='" + action + '\'' +
                ", selection='" + selection + '\'' +
                ", values=" + values +
                ", operations=" + operations +
                '}';
    }

    @Override
    public JsonElement getJson() {
        JsonObject json = new JsonObject();
        json.addProperty("action", action);

        if (selection != null) {
            JsonObject selectionObj = new JsonObject();
            selectionObj.addProperty("type", selection);
            json.add("selection", selectionObj);
        }

        JsonArray valuesArray = new JsonArray();
        if (values != null)
            values.forEach(node -> valuesArray.add(node.getJson()));

        JsonArray operationsArray = new JsonArray();

        if (operations != null)
            operations.forEach(node -> operationsArray.add(node.getJson()));

        json.add("values", valuesArray);
        if (!operationsArray.isEmpty()) {
            json.add("operations", operationsArray);
        }
        return json;
    }
}
