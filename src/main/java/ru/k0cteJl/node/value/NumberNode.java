package ru.k0cteJl.node.value;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public record NumberNode(int value) implements ValueNode {

    @Override
    public String getType() {
        return "number";
    }

    @Override
    public JsonElement getJson() {
        JsonObject json = new JsonObject();
        json.addProperty("type", getType());
        json.addProperty(getType(), value);
        return json;
    }
}
