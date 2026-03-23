package org.example.mocks;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.verification.LoggedRequest;
import com.google.gson.Gson;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.model.Event;
import org.example.service.HttpServiceImpl;
import org.example.service.ServiceInterface;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;


/**
 * Заглушка с реализацией WireMock, использующая HttpServiceImpl для отправки запросов
 */

public class MockHttpService implements ServiceInterface, MockInterface {
    private static final Logger logger = LogManager.getLogger(MockHttpService.class);
    private static final String EVENTS_PATH = "/api/events";
    private final WireMockServer wireMockServer;
    private final HttpServiceImpl httpServiceImpl;
    private final Gson gson;
    private final List<Event> receivedEvents;

    public MockHttpService() {
        this(0); // Используем 0 для автоматического выбора свободного порта
    }

    public MockHttpService(int port) {
        this.wireMockServer = new WireMockServer(WireMockConfiguration.wireMockConfig().port(port));
        this.gson = new Gson();
        this.receivedEvents = new ArrayList<>();
        start();
        this.httpServiceImpl = new HttpServiceImpl(getEndpoint());
    }

    private void start() {
        wireMockServer.start();
        WireMock.configureFor("localhost", wireMockServer.port());
        setupStub();
    }

    private void setupStub() {
        stubFor(post(urlPathEqualTo(EVENTS_PATH))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"status\":\"ok\"}")));
    }

    @Override
    public void sendEvent(Event event) {
        receivedEvents.add(event);
        try {
            // Используем HttpServiceImpl для отправки запроса
            httpServiceImpl.sendEvent(event);
            logger.info("Mock HTTP: Событие отправлено на '" + getEndpoint() + "', ID события: " + event.getId());
        } catch (Exception e) {
            logger.error("Ошибка при отправке HTTP запроса: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public String getEndpoint() {
        return "http://localhost:" + wireMockServer.port() + EVENTS_PATH;
    }

    public int getRequestCount() {
        return findAll(postRequestedFor(urlPathEqualTo(EVENTS_PATH))).size();
    }

    public boolean wasEventReceived(int eventId) {
        List<LoggedRequest> requests =
                findAll(postRequestedFor(urlPathEqualTo(EVENTS_PATH)));

        return requests.stream().anyMatch(request -> {
            try {
                String body = request.getBodyAsString();
                Event event = gson.fromJson(body, Event.class);
                return event.getId() == eventId;
            } catch (Exception e) {
                return false;
            }
        });
    }

    public List<Event> getReceivedEvents() {
        return new ArrayList<>(receivedEvents);
    }

    @Override
    public void reset() {
        receivedEvents.clear();
        wireMockServer.resetAll();
        setupStub();
        logger.info("Mock HTTP: Сервис сброшен в начальное состояние");
    }

    @Override
    public void processEvent(Event event) {
        try {
            sendEvent(event);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при отправке события", e);
        }
    }

    @Override
    public int getProcessedCount() {
        return getRequestCount();
    }

    @Override
    public boolean wasProcessed(int id) {
        return wasEventReceived(id);
    }

    @Override
    public void saveEvent(Event event) {
        // Для HTTP сервиса операция saveEvent не применима
        throw new UnsupportedOperationException("Метод saveEvent не поддерживается в MockHttpService");
    }

    @Override
    public Event getEvent(int id) {
        // Для HTTP сервиса операция getEvent не применима
        throw new UnsupportedOperationException("Метод getEvent не поддерживается в MockHttpService");
    }

    @Override
    public int getEventCount() {
        // Для HTTP сервиса операция getEventCount не применима
        throw new UnsupportedOperationException("Метод getEventCount не поддерживается в MockHttpService");
    }

    @Override
    public List<String> getMessages() {
        // Для HTTP сервиса операция getMessages не применима
        throw new UnsupportedOperationException("Метод getMessages не поддерживается в MockHttpService");
    }
}
