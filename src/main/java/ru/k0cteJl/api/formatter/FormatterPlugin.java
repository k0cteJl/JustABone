package ru.k0cteJl.api.formatter;

/**
 * Основа любого плагина <b>JustABone</b>.
 * Содержит все необходимые функции для работы плагина.
 */
public interface FormatterPlugin {

    /**
     * Вызывается после того как ваш плагин был загружен.
     */
    void onLoad();

    /**
     * Уникальный идентификатор используется для различения вашего плагина от других.
     * По уникальному идентификатору будет видно, где вызываются ошибки, какие плагины не совместимы.
     *
     * @return Уникальный идентификатор плагина.
     */
    String getId();

    /**
     * @return Главный класс Formatter.
     */
    Formatter getFormatter();

    /**
     * @return Приоритет.
     */
    FormatterPriority getPriority();
    
}
