
package org.example.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.model.Event;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Сервис для обработки событий из JSON-файла.
 */
public class EventProcessor {
    private static final Logger logger = LogManager.getLogger(EventProcessor.class);
    private final Gson gson;
    private final List<Event> events;

    public EventProcessor() {
        this.gson = new Gson();
        this.events = new ArrayList<>();
    }

    public void loadEventsFromFile(String filePath) throws IOException {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(filePath);
             InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {

            Type listType = new TypeToken<List<Event>>() {
            }.getType();
            List<Event> loadedEvents = gson.fromJson(reader, listType);

            if (loadedEvents != null) {
                events.clear();
                events.addAll(loadedEvents);
            }
        }
    }


    public void processEvent(Event event, ServiceInterface httpService, ServiceInterface dbService, ServiceInterface kafkaService) {
        try {
            switch (event.getActionType()) {
                case "HTTP":
                    processHttpEvent(event, httpService);
                    break;
                case "DB":
                    processDbEvent(event, dbService);
                    break;
                case "KAFKA":
                    processKafkaEvent(event, kafkaService);
                    break;
                default:
                    logger.warn("Unknown event type: {}", event.getActionType());
            }
        } catch (Exception e) {
            logger.error("Error processing event with ID {}: {}", event.getId(), e.getMessage(), e);
        }
    }

    /**
     * Обрабатывает HTTP событие.
     *
     * @param event       событие
     * @param httpService HTTP сервис
     */
    private void processHttpEvent(Event event, ServiceInterface httpService) throws IOException {
        logger.debug("Processing HTTP event: {}", event);
        httpService.sendEvent(event);
    }

    /**
     * Обрабатывает DB событие.
     *
     * @param event     событие
     * @param dbService База данных
     */
    private void processDbEvent(Event event, ServiceInterface dbService) {
        logger.debug("Processing DB event: {}", event);
        dbService.saveEvent(event);
    }

    /**
     * Обрабатывает Kafka событие.
     *
     * @param event        событие
     * @param kafkaService Kafka сервис
     */
    private void processKafkaEvent(Event event, ServiceInterface kafkaService) throws IOException {
        logger.debug("Processing Kafka event: {}", event);
        kafkaService.sendEvent(event);
    }

    /**
     * Получает список загруженных событий.
     *
     * @return копия списка событий
     */
    public List<Event> getEvents() {
        return new ArrayList<>(events);
    }

    /**
     * Находит событие по указанному actionType.
     *
     * @param actionType тип действия для поиска
     * @return найденное событие или null, если не найдено
     */
    public Event findEventByActionType(String actionType) {
        return events.stream()
                .filter(e -> actionType.equals(e.getActionType()))
                .findFirst()
                .orElse(null);
    }

}
