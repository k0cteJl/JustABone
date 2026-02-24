package ru.k0cteJl.node.value;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public record StringNode(String value) implements ValueNode {

    @Override
    public String getType() {
        return "text";
    }

    @Override
    public JsonElement getJson() {
        JsonObject json = new JsonObject();
        json.addProperty("parsing", "legacy");
        json.addProperty("type", getType());
        json.addProperty(getType(), value);
        return json;
    }
}
