package ru.k0cteJl.node;

import com.google.gson.JsonElement;

/**
 * Нода, является удобным видом <code>JsonElement</code>
 * Почти все повторяющие Json конструкции были разбиты на Node классы.
 * Компилятор возвращает и собирает именно ноды, вместо кучи одинаковых Json.
 */
public interface Node {

    /**
     * Каждая нода должна иметь Json представление для финальной сборки.
     * @return Json элемент.
     */
    JsonElement getJson();

}