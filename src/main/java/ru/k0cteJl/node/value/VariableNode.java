package ru.k0cteJl.node.value;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public record VariableNode(String name, String scope) implements ValueNode {

    public VariableNode(String name, char scope) {
        this(name);

        switch (scope) {
            case 'r' -> this.scope = "line";
            case 'l' -> this.scope = "local";
            case 'g' -> this.scope = "game";
            case 's' -> this.scope = "saved";
            default -> this.scope = "unknown";
        }
    }

    @Override
    public String getType() {
        return "variable";
    }

    @Override
    public JsonElement getJson() {
        JsonObject json = new JsonObject();
        json.addProperty("type", getType());
        json.addProperty(getType(), name);
        json.addProperty("scope", scope);
        return json;
    }
}
