
package org.example.service;

import com.google.gson.Gson;
import okhttp3.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.model.Event;

import java.io.IOException;
import java.util.List;

/**
 * Реализация HTTP сервиса для отправки событий.
 */
public class HttpServiceImpl implements ServiceInterface {
    private static final Logger logger = LogManager.getLogger(HttpServiceImpl.class);
    private static final String DEFAULT_ENDPOINT = "http://localhost:8080/api/events";
    private final String endpoint;
    private final OkHttpClient httpClient;
    private final Gson gson;

    public HttpServiceImpl() {
        this(DEFAULT_ENDPOINT);
    }

    public HttpServiceImpl(String endpoint) {
        this.endpoint = endpoint;
        this.httpClient = new OkHttpClient();
        this.gson = new Gson();
    }

    @Override
    public void sendEvent(Event event) throws IOException {
        String json = gson.toJson(event);
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));
        Request request = new Request.Builder()
                .url(endpoint)
                .post(body)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                logger.error("HTTP error: {}", response.code());
                throw new IOException("HTTP error: " + response.code());
            }
            logger.info("HTTP: Event sent to '{}': {}", endpoint, json);
        }
    }

    @Override
    public String getEndpoint() {
        return endpoint;
    }

    @Override
    public void reset() {
        // Для HTTP сервиса нет состояния, которое нужно сбрасывать
        logger.info("HTTP Service: Reset called (no state to reset)");
    }

    @Override
    public void processEvent(Event event) {
        try {
            sendEvent(event);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при отправке события", e);
        }
    }

    @Override
    public int getProcessedCount() {
        // В базовой реализации HTTP сервиса нет подсчета отправленных запросов
        // Этот метод может быть переопределен в подклассах
        throw new UnsupportedOperationException("Метод getProcessedCount не поддерживается в базовой реализации");
    }

    @Override
    public boolean wasProcessed(int id) {
        // В базовой реализации HTTP сервиса нет отслеживания отправленных запросов
        // Этот метод может быть переопределен в подклассах
        throw new UnsupportedOperationException("Метод wasProcessed не поддерживается в базовой реализации");
    }

    @Override
    public void saveEvent(Event event) {
        // Для HTTP сервиса операция saveEvent не применима
        throw new UnsupportedOperationException("Метод saveEvent не поддерживается в HttpServiceImpl");
    }

    @Override
    public Event getEvent(int id) {
        // Для HTTP сервиса операция getEvent не применима
        throw new UnsupportedOperationException("Метод getEvent не поддерживается в HttpServiceImpl");
    }

    @Override
    public int getEventCount() {
        // Для HTTP сервиса операция getEventCount не применима
        throw new UnsupportedOperationException("Метод getEventCount не поддерживается в HttpServiceImpl");
    }

    @Override
    public List<String> getMessages() {
        // Для HTTP сервиса операция getMessages не применима
        throw new UnsupportedOperationException("Метод getMessages не поддерживается в HttpServiceImpl");
    }
}
