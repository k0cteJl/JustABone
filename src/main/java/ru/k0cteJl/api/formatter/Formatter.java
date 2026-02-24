package ru.k0cteJl.api.formatter;

import ru.k0cteJl.lexer.Token;
import ru.k0cteJl.node.OperationNode;
import ru.k0cteJl.node.RootNode;
import ru.k0cteJl.node.value.ValueNode;

import java.util.List;

/**
 * Formatter необходим, чтобы изменять токены до начала компиляции или добавления своего синтаксического сахара.
 */
public interface Formatter {

    /**
     * Данная функция вызывается перед компилированием токенов в ноды.
     * Вы можете изменить токены как вам угодно, возможно добавляя свои специальные.
     * Нет гарантии, что к вам придут изначальные токены, т.к. другие плагины приоритетом выше могут изменить их раньше.
     *
     * @param tokens Список токенов.
     * @return Возвращает изменённый список токенов.
     */
    List<Token> formatTokens(List<Token> tokens);

    OperationNode formatOperationNode(List<Token> tokens);

    RootNode formatRootNode(List<Token> tokens);

    /**
     * Данная функция вызывается при компиляции неизвестных значений, например:
     * <p><code>
     *     дейтвие::дейтвие(параметр=значение, ...)
     *     имя_функции(значение, ...)
     * </code></p>
     *
     * @param tokens Значение.
     * @return Возвращает изменённый список токенов.
     */
    ValueNode formatValue(List<Token> tokens);
}
