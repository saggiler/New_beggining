package org.example;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public class AirportHandler implements HttpHandler {

    private final AirportService service;
    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    public AirportHandler(AirportService service) {
        this.service = service;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        try {
            String method = exchange.getRequestMethod();

            switch (method) {
                case "GET":
                    handleGet(exchange);
                    break;
                case "POST":
                    handlePost(exchange);
                    break;
                case "PATCH":
                    handlePatch(exchange);
                    break;
                case "DELETE":
                    handleDelete(exchange);
                    break;
                default:
                    exchange.sendResponseHeaders(405, -1);
            }

        } catch (RuntimeException e) {
            sendJson(exchange, 500, Map.of("error", "Internal Server Error"));
        }
    }

    private void handleGet(HttpExchange exchange) throws IOException {
        String code = extractCode(exchange);

        if (code == null) {
            List<Airport> airports = service.getAll();
            sendJson(exchange, 200, airports);

        } else {
            try {
                Airport airport = service.getByCode(code);
                sendJson(exchange, 200, airport);
            } catch (RuntimeException e) {
                sendJson(exchange, 404, Map.of("error", "Not found"));
            }
        }
    }

    private void handleDelete(HttpExchange exchange) throws IOException {

        String code = extractCode(exchange);

        if (code == null) {
            sendJson(exchange, 400, Map.of("error", "Code required"));
            return;
        }

        try {
            service.delete(code);
            System.out.println("DELETE FINISHED");
            exchange.sendResponseHeaders(204, -1);
        } catch (RuntimeException | IOException e) {
            sendJson(exchange, 404, Map.of("error", "Not found"));
        }
    }

    private void handlePatch(HttpExchange exchange) throws IOException {
        String code = extractCode(exchange);

        if (code == null) {
            sendJson(exchange, 400, Map.of("error", "Code required"));
            return;
        }

        String body = readBody(exchange);
        Airport airport = gson.fromJson(body, Airport.class);

        try {
            service.update(code, airport);
            sendJson(exchange, 200, Map.of("message", "Updated"));
        } catch (RuntimeException e) {
            sendJson(exchange, 404, Map.of("error", "Not found"));
        }
    }

    private void handlePost(HttpExchange exchange) throws IOException {
        String body = readBody(exchange);

        Airport airport = gson.fromJson(body, Airport.class);

        service.create(airport);

        sendJson(exchange, 201, airport);
    }

    private String extractCode(HttpExchange exchange) {
        String path = exchange.getRequestURI().getPath();
        String[] parts = path.split("/");

        if (parts.length == 3) {
            return parts[2];
        }
        return null;
    }

    private String readBody(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private void sendJson(HttpExchange exchange, int status, Object data) throws IOException {

        String json = gson.toJson(data);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
