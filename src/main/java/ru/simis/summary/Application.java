package ru.simis.summary;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

public final class Application {
    private Application() { }

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.createContext("/health", exchange -> respond(exchange, 200,
                "{\"status\":\"ok\"}"));
        server.createContext("/api/summary", Application::summary);
        server.createContext("/", Application::index);
        server.setExecutor(Executors.newFixedThreadPool(4));
        Runtime.getRuntime().addShutdownHook(new Thread(() -> server.stop(0)));
        server.start();
        System.out.println("Number Summary API listening on port " + port);
    }

    private static void summary(HttpExchange exchange) throws IOException {
        try {
            if (!"GET".equals(exchange.getRequestMethod())) {
                respond(exchange, 405, "{\"error\":\"Метод не поддерживается\"}");
                return;
            }
            String raw = queryParameter(exchange.getRequestURI().getRawQuery(), "values");
            if (raw == null) {
                respond(exchange, 400, "{\"error\":\"Передайте параметр values\"}");
                return;
            }
            String[] parts = raw.split(",", -1);
            double[] values = new double[parts.length];
            for (int i = 0; i < parts.length; i++) {
                values[i] = Double.parseDouble(parts[i].trim());
            }
            respond(exchange, 200, NumberSummary.of(values).toJson());
        } catch (IllegalArgumentException exception) {
            respond(exchange, 400, "{\"error\":\"Нужен список конечных чисел через запятую\"}");
        }
    }

    private static String queryParameter(String query, String name) {
        if (query == null) return null;
        for (String pair : query.split("&")) {
            String[] keyValue = pair.split("=", 2);
            if (URLDecoder.decode(keyValue[0], StandardCharsets.UTF_8).equals(name)) {
                return keyValue.length == 2 ? URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8) : "";
            }
        }
        return null;
    }

    private static void index(HttpExchange exchange) throws IOException {
        if (!"/".equals(exchange.getRequestURI().getPath())) {
            respond(exchange, 404, "{\"error\":\"Not found\"}");
            return;
        }
        String html = "<!doctype html><html lang='ru'><meta charset='utf-8'>"
                + "<meta name='viewport' content='width=device-width'>"
                + "<title>Сводка чисел</title><body style='font-family:sans-serif;max-width:640px;margin:3rem auto'>"
                + "<h1>Сводка чисел</h1><p>Введите числа через запятую:</p>"
                + "<input id='values' value='2, 4, 8, 16' style='padding:.7rem;width:70%'> "
                + "<button onclick='calculate()'>Рассчитать</button><pre id='result'></pre>"
                + "<script>async function calculate(){const r=await fetch('/api/summary?values='+"
                + "encodeURIComponent(document.querySelector('#values').value));"
                + "document.querySelector('#result').textContent=JSON.stringify(await r.json(),null,2);}</script>"
                + "</body></html>";
        byte[] body = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        exchange.sendResponseHeaders(200, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }

    private static void respond(HttpExchange exchange, int status, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }
}
