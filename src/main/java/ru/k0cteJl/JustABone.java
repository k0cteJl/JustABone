package ru.k0cteJl;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import ru.k0cteJl.api.ConsoleLogger;
import ru.k0cteJl.api.JABFunction;
import ru.k0cteJl.api.NodeFunction;
import ru.k0cteJl.api.ParameterizedNodeFunction;
import ru.k0cteJl.api.formatter.FormatterPlugin;
import ru.k0cteJl.compiler.Compiler;
import ru.k0cteJl.lexer.Lexer;
import ru.k0cteJl.lexer.Token;
import ru.k0cteJl.node.RootNode;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLClassLoader;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class JustABone {
    private final static Map<String, FormatterPlugin> PLUGINS = new HashMap<>();
    private final static Map<String, NodeFunction> FUNCTIONS = new HashMap<>();
    private final static Map<String, ParameterizedNodeFunction> PARAMETERIZED_FUNCTIONS = new HashMap<>();
    private final static List<String> SPECIAL_KEYWORDS = new ArrayList<>();
    private final static List<URLClassLoader> CLASS_LOADERS = new ArrayList<>();

    public final static ConsoleLogger LOGGER = new ConsoleLogger("JustABone");
    public static File JAR_DIR;

    /**
     * Загружает все плагины из папки <b>plugins</b>
     */
    private static void loadPlugins() {
        Path pluginsDir = Paths.get("plugins");
        LOGGER.logInfo("Поиск плагинов по пути: " + pluginsDir.toAbsolutePath());

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(pluginsDir)) {
            for (Path jarPath : stream) {
                if (!jarPath.getFileName().toString().toLowerCase().endsWith(".jar")) {
                    continue;
                }

                URL jarUrl = jarPath.toUri().toURL();
                URLClassLoader classLoader = new URLClassLoader("Plugin", new URL[]{jarUrl}, FormatterPlugin.class.getClassLoader());
                CLASS_LOADERS.add(classLoader);

                ServiceLoader<FormatterPlugin> loader = ServiceLoader.load(FormatterPlugin.class, classLoader);

                loader.forEach(formatterPlugin -> {
                    formatterPlugin.onLoad();

                    PLUGINS.put(formatterPlugin.getId(), formatterPlugin);
                    LOGGER.logInfo("Загружен плагин: " + formatterPlugin.getId());
                });
            }
        } catch (Exception e) {
            LOGGER.logError("Произошла ошибка во время загрузки плагинов!");
        }
    }

    /**
     * Добавляет специальные ключевые слова для специального токена <code>SPECIAL</code>.
     * Эти токены могут быть использованы Formatter'ом для быстрого поиска.
     */
    public static void addSpecialKeywords(String... keywords) {
        SPECIAL_KEYWORDS.addAll(Arrays.asList(keywords));
    }

    public static boolean isSpecialKeyword(String keyword) {
        return SPECIAL_KEYWORDS.contains(keyword);
    }

    /**
     * Создание функции как в классических языках программирования, включая параметры без явного указания.
     * Параметрами являются токены, по очереди собранные в списке.
     * @param name Имя функции
     * @param function Функция
     */
    public static void registerFunction(String name, NodeFunction function) {
        FUNCTIONS.put(name, function);
    }

    /**
     * Создание функции как в классических языках программирования, включая параметры с явными указаниями.
     * Параметрами являются токены, собранные по ключам.
     * @param name Имя функции
     * @param function Функция
     */
    public static void registerParameterizedFunction(String name, ParameterizedNodeFunction function) {
        PARAMETERIZED_FUNCTIONS.put(name, function);
    }

    public static boolean isFunctionExists(String functionName) {
        return FUNCTIONS.containsKey(functionName) || PARAMETERIZED_FUNCTIONS.containsKey(functionName);
    }

    public static JABFunction getFunction(String functionName) {
        return FUNCTIONS.get(functionName) == null ? PARAMETERIZED_FUNCTIONS.get(functionName) : FUNCTIONS.get(functionName);
    }

    /**
     * Возвращает отсортированный список плагинов по весу их приоритета.
     * @param reversed Если <b>true</b>, то функция вернёт список в обратном порядке.
     * @return Отсортированный список плагинов.
     */
    public static List<FormatterPlugin> getPluginsByPriority(boolean reversed) {
        List<FormatterPlugin> list = PLUGINS
                .values()
                .stream()
                .sorted(Comparator.comparingInt(value -> value.getPriority().getWeight()))
                .toList();

        return reversed ? list.reversed() : list;
    }

    public static boolean isPluginLoaded(String pluginName) {
        return PLUGINS.containsKey(pluginName);
    }

    public static RootNode compile(String source) {
        try {
            Lexer lexer = new Lexer(source);
            List<Token> tokens = lexer.tokenize();

            Compiler compiler = new Compiler(tokens);
            return compiler.compile();
        } catch (Exception e) {
            LOGGER.logError("Произошла ошибка во время компиляции!");
            LOGGER.logInfo(e.getMessage());
            return new RootNode();
        }
    }

    public static void main(String[] args) throws URISyntaxException, IOException {
        LOGGER.logInfo("Загрузка плагинов...");

        loadPlugins();

        if (PLUGINS.isEmpty()) {
            LOGGER.logInfo("Плагины не найдены!");
        } else {
            LOGGER.logInfo("Плагины загружены!");
        }

        String jarPath = JustABone.class
                .getProtectionDomain()
                .getCodeSource()
                .getLocation()
                .toURI()
                .getPath();

        JAR_DIR = new File(jarPath).getParentFile();

        int i = 0;
        do {
            switch (args[i]) {
                case "-c" -> { // -c path/to/file.jab
                    LOGGER.logInfo("Компиляция файла");

                    File file = new File(JAR_DIR, args[i + 1]);
                    String content = Files.readString(file.toPath());

                    RootNode root = compile(content);

                    File exitFile = new File(JAR_DIR, args[i + 1] + ".json");
                    try {
                        Files.deleteIfExists(exitFile.toPath());
                    } catch (Exception _) {
                    }

                    if (!exitFile.createNewFile()) {
                        LOGGER.logInfo("Данные запишутся поверх старых! Возможно возникнут артефакты...");
                    }

                    byte[] buffer = root.getJson().toString().getBytes();
                    Files.write(exitFile.toPath(), buffer, StandardOpenOption.WRITE);
                    LOGGER.logInfo("Данные записаны в " + exitFile.getName());
                }
                case "-cp" -> { // -cp path/to/file.jab
                    LOGGER.logInfo("Компиляция файла...");

                    File file = new File(JAR_DIR, args[i + 1]);
                    String content = Files.readString(file.toPath());

                    RootNode root = compile(content);

                    Gson gson = new Gson();

                    HttpClient client = HttpClient.newHttpClient();
                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create("https://m.justmc.ru/api/upload"))
                            .header("Content-Type", "application/json")
                            .POST(HttpRequest.BodyPublishers.ofString(root.getJson().toString()))
                            .build();

                    try {
                        HttpResponse<String> response = client.send(request,
                                HttpResponse.BodyHandlers.ofString());

                        JsonObject jsonResponse = gson.fromJson(response.body(), JsonObject.class);

                        String id = jsonResponse.get("id").getAsString();
                        LOGGER.logInfo("Код успешно сохранён на сервере.");
                        LOGGER.logInfo("\"Чтобы вставить код в вам мир используйте команду: /module loadUrl force https://m.justmc.ru/api/" + id);
                    } catch (InterruptedException e) {
                        LOGGER.logInfo("Ошибка сохранения кода на сервер. Попробуйте скомпилировать с флагом '-c' вместо '-cp'");
                        LOGGER.logError(e.getMessage());
                    }
                }
                case "-debug" -> { // -debug path/to/file.jab
                    String content = Files.readString(Paths.get(Objects.requireNonNull(JustABone.class.getClassLoader().getResource(args[i + 1])).toURI()), StandardCharsets.UTF_8);
                    RootNode root = compile(content);

                    System.out.println(root.getJson());
                }
            }

            i++;
        } while (i < args.length);

        for (URLClassLoader loader : CLASS_LOADERS) {
            try {
                loader.close();
            } catch (Exception e) {
                LOGGER.logError(e.getMessage());
            }
        }
    }
}
