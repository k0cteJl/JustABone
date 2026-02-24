package ru.k0cteJl.node.value;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.HashMap;
import java.util.Map;

public class MapNode implements ValueNode {

    private final Map<ValueNode, ValueNode> values = new HashMap<>();

    @Override
    public String getType() {
        return "map";
    }

    public void add(ValueNode key, ValueNode value) {
        this.values.put(key, value);
    }

    public Map<ValueNode, ValueNode> getValues() {
        return values;
    }

    @Override
    public JsonElement getJson() {
        JsonObject json = new JsonObject();
        json.addProperty("type", getType());

        JsonObject object = new JsonObject();
        values.forEach((k, v) -> {
            String key = k.getJson().toString();
            JsonElement value = v.getJson();
            object.add(key, value);
        });

        json.add("values", object);
        return json;
    }

}
