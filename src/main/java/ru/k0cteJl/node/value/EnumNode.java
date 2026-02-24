package ru.k0cteJl.node.value;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public record EnumNode(String value) implements ValueNode {

    @Override
    public String getType() {
        return "enum";
    }

    @Override
    public JsonElement getJson() {
        JsonObject json = new JsonObject();
        json.addProperty("type", getType());
        json.addProperty(getType(), value);
        return json;
    }
}
