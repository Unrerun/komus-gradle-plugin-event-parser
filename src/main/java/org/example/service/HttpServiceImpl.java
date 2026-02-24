
package org.example.service;

import com.google.gson.Gson;
import okhttp3.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.model.Event;

import java.io.IOException;

/**
 * Реализация HTTP сервиса для отправки событий.
 */
public class HttpServiceImpl implements HttpService {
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
}
