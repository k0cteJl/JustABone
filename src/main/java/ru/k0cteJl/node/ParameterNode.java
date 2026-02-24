package ru.k0cteJl.node;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import ru.k0cteJl.node.value.ValueNode;

/**
 * Нода параметр. Имеет ключ и значение
 */
public class ParameterNode implements Node {

    private final String name;
    private ValueNode value;

    public ParameterNode(String name, ValueNode value) {
        this.name = name;
        this.value = value;
    }

    public void setValue(ValueNode value) {
        this.value = value;
    }

    public ValueNode getValue() {
        return value;
    }

    @Override
    public String toString() {
        return "ParameterNode{" +
                "name='" + name + '\'' +
                ", value=" + value +
                '}';
    }

    @Override
    public JsonElement getJson() {
        JsonObject json = new JsonObject();
        json.addProperty("name", name);
        json.add("value", value.getJson());
        return json;
    }
}
