package ru.k0cteJl.node.value;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class ArrayNode implements ValueNode {

    private final List<ValueNode> nodes = new ArrayList<>();

    @Override
    public String getType() {
        return "array";
    }

    public void add(ValueNode node) {
        this.nodes.add(node);
    }

    public List<ValueNode> getNodes() {
        return nodes;
    }

    @Override
    public JsonElement getJson() {
        JsonObject json = new JsonObject();
        json.addProperty("type", getType());

        JsonArray array = new JsonArray();
        nodes.forEach(valueNode -> array.add(valueNode.getJson()));

        json.add("values", array);
        return json;
    }

}
