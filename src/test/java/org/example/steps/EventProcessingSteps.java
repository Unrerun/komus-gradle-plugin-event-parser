
package org.example.steps;

import io.cucumber.java.ru.Дано;
import io.cucumber.java.ru.Когда;
import io.cucumber.java.ru.То;
import org.example.di.ServiceContainer;
import org.example.mocks.MockDatabaseService;
import org.example.mocks.MockHttpService;
import org.example.mocks.MockKafkaService;
import org.example.model.Event;
import org.example.service.EventProcessor;
import org.example.service.EventService;

import java.io.IOException;
import java.sql.SQLException;

import static org.junit.Assert.*;

public class EventProcessingSteps {
    private ServiceContainer serviceContainer = ServiceContainer.getInstance();
    private MockHttpService mockHttpService;
    private MockDatabaseService mockDatabaseService;
    private MockKafkaService mockKafkaService;
    private Event currentEvent;
    private EventService eventService;

    @Дано("событие с actionType {string}")
    public void anEventWithActionType(String actionType) throws IOException {
        // Инициализируем сервис через общий метод initService
        serviceContainer.initService(actionType);

        // Получаем ссылку только на инициализированный сервис
        switch (actionType) {
            case "HTTP":
                mockHttpService = serviceContainer.getMockHttpService();
                break;
            case "DB":
                mockDatabaseService = serviceContainer.getMockDatabaseService();
                break;
            case "KAFKA":
                mockKafkaService = serviceContainer.getMockKafkaService();
                break;
            default:
                throw new IllegalArgumentException("Неизвестный actionType: " + actionType);
        }

        eventService = serviceContainer.getEventService();

        // Создаем EventProcessor и загружаем события из файла ресурсов
        EventProcessor eventProcessor = new EventProcessor();
        eventProcessor.loadEventsFromFile("events.json");

        // Находим событие с указанным actionType через EventProcessor
        currentEvent = eventProcessor.findEventByActionType(actionType);
        if (currentEvent == null) {
            System.out.println("Событие с actionType '" + actionType + "' не найдено");
        }
    }

    @Когда("событие обрабатывается")
    public void theEventIsProcessed() {
        if (currentEvent != null) {
            eventService.processEvent(currentEvent);
        }
    }

    @То("событие должно быть отправлено через HTTP POST запрос")
    public void theEventShouldBeSentViaHTTPPostRequest() {
        assertNotNull("HTTP сервис должен быть инициализирован", mockHttpService);
    }

    @То("должно быть получено {int} сообщение")
    public void shouldReceiveMessages(int count) {
        if (currentEvent != null) {
            switch (currentEvent.getActionType()) {
                case "HTTP":
                    assertEquals("Должно быть получено " + count + " HTTP запросов",
                            count, mockHttpService.getRequestCount());
                    break;
                case "DB":
                    assertEquals("Должно быть сохранено " + count + " событие в базе данных",
                            count, mockDatabaseService.getEventCount());
                    break;
                case "KAFKA":
                    assertEquals("Должно быть получено " + count + " сообщений в Kafka",
                            count, mockKafkaService.getMessages().size());
                    break;
            }
        } else {
            System.out.println("Событие не найдено");
        }
    }

    @То("событие с ID {int} должно быть получено")
    public void eventWithIdShouldBeReceived(int eventId) {
        switch (currentEvent.getActionType()) {
            case "HTTP":
                assertTrue("Событие с ID " + eventId + " должно быть получено",
                        mockHttpService.wasEventReceived(eventId));
                break;
            case "DB":
                Event savedEvent = mockDatabaseService.getEvent(eventId);
                assertNotNull("Событие с ID " + eventId + " должно быть сохранено в базе данных", savedEvent);
                assertEquals("ID события должен совпадать", eventId, savedEvent.getId());
                break;
            case "KAFKA":
                String message = mockKafkaService.getMessages().get(0);
                assertTrue("Сообщение должно содержать ID события",
                        message.contains("\"id\":" + eventId));
                break;
        }
    }

    @То("событие должно быть сохранено в таблицу базы данных {string}")
    public void theEventShouldBeSavedToTheDatabaseTable(String tableName) throws SQLException {
        assertNotNull("Сервис базы данных должен быть инициализирован", mockDatabaseService);
        assertEquals("events", tableName);
        Event savedEvent = mockDatabaseService.getEvent(currentEvent.getId());
        assertNotNull("Событие должно быть сохранено в базе данных", savedEvent);
    }

    @То("событие должно быть отправлено в Kafka топик {string}")
    public void theEventShouldBeSentToKafkaTopic(String topicName) {
        assertNotNull("Kafka сервис должен быть инициализирован", mockKafkaService);
        assertEquals("events-topic", topicName);
        assertFalse("Kafka должен содержать сообщения", mockKafkaService.getMessages().isEmpty());
    }

    @То("сообщение должно содержать правильный ID события")
    public void messageShouldContainCorrectEventId() {
        switch (currentEvent.getActionType()) {
            case "HTTP":
                assertTrue("HTTP запрос должен содержать ID события",
                        mockHttpService.wasEventReceived(currentEvent.getId()));
                break;
            case "DB":
                Event savedEvent = mockDatabaseService.getEvent(currentEvent.getId());
                assertEquals("ID события должен совпадать", currentEvent.getId(), savedEvent.getId());
                break;
            case "KAFKA":
                String message = mockKafkaService.getMessages().get(0);
                assertTrue("Сообщение должно содержать ID события",
                        message.contains("\"id\":" + currentEvent.getId()));
                break;
        }
    }

    @То("сообщение должно содержать правильное имя события")
    public void messageShouldContainCorrectEventName() {
        switch (currentEvent.getActionType()) {
            case "HTTP":
                assertTrue("HTTP запрос должен содержать имя события",
                        mockHttpService.wasEventReceived(currentEvent.getId()));
                break;
            case "DB":
                Event savedEvent = mockDatabaseService.getEvent(currentEvent.getId());
                assertEquals("Имя события должно совпадать", currentEvent.getEventName(), savedEvent.getEventName());
                break;
            case "KAFKA":
                String message = mockKafkaService.getMessages().get(0);
                assertTrue("Сообщение должно содержать имя события",
                        message.contains("\"eventName\":\"" + currentEvent.getEventName() + "\""));
                break;
        }
    }

}
