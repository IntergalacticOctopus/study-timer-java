import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

final class StudyServer {
    static void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", StudyServer::handle);
        server.start();
        System.out.println("Study Timer listening on port " + port);
    }

    private static void handle(HttpExchange request) throws IOException {
        try (request) {
            if (!request.getRequestMethod().equals("GET")) {
                request.getResponseHeaders().set("Allow", "GET");
                respond(request, 405, "{\"error\":\"GET only\"}");
                return;
            }
            switch (request.getRequestURI().getPath()) {
                case "/health" -> respond(request, 200, "{\"status\":\"ok\"}");
                case "/plan" -> {
                    try {
                        long total = calculate(request.getRequestURI().getRawQuery());
                        respond(request, 200, "{\"totalMinutes\":" + total + "}");
                    } catch (IllegalArgumentException ex) {
                        respond(request, 400, "{\"error\":\"Invalid study plan\"}");
                    }
                }
                default -> respond(request, 404, "{\"error\":\"Not found\"}");
            }
        }
    }

    static long calculate(String query) {
        if (query == null) throw new IllegalArgumentException();
        Map<String, Integer> values = new HashMap<>();
        for (String part : query.split("&", -1)) {
            String[] pair = part.split("=", 2);
            if (pair.length != 2 || !pair[1].matches("[0-9]{1,10}")
                    || values.put(pair[0], Integer.valueOf(pair[1])) != null) {
                throw new IllegalArgumentException();
            }
        }
        if (!values.keySet().equals(java.util.Set.of("sessions", "focus", "pause"))) {
            throw new IllegalArgumentException();
        }
        return StudyTimer.totalMinutes(values.get("sessions"), values.get("focus"), values.get("pause"));
    }

    private static void respond(HttpExchange request, int status, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        request.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        request.sendResponseHeaders(status, body.length);
        request.getResponseBody().write(body);
    }
}
