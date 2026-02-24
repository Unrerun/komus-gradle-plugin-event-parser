
package org.example.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.example.model.Event;

import java.lang.reflect.Type;
import java.util.List;

public class EventService {
    private static final String HTTP_ENDPOINT = "http://localhost:8080/api/events";

    private final Gson gson;
    private final HttpService httpService;
    private final DatabaseService databaseService;
    private final KafkaService kafkaService;

    public EventService() {
        this.gson = new Gson();
        this.httpService = new HttpServiceImpl();
        this.databaseService = new DatabaseServiceImpl();
        this.kafkaService = new KafkaServiceImpl();
    }

    public EventService(HttpService httpService, DatabaseService databaseService, KafkaService kafkaService) {
        this.gson = new Gson();
        this.httpService = httpService;
        this.databaseService = databaseService;
        this.kafkaService = kafkaService;
    }

    /**
     * Загружает события из строки JSON.
     * @param content строка с JSON содержимым
     * @return список событий
     */
    public List<Event> loadEventsFromContent(String content) {
        Type listType = new TypeToken<List<Event>>(){}.getType();
        return gson.fromJson(content, listType);
    }

    /**
     * Обрабатывает событие, используя EventProcessor.
     * @param event событие для обработки
     */
    public void processEvent(Event event) {
        EventProcessor processor = new EventProcessor();
        processor.processEvent(event, httpService, databaseService, kafkaService);
    }

    public void close() {
        if (databaseService instanceof DatabaseServiceImpl) {
            ((DatabaseServiceImpl) databaseService).close();
        }
    }

    public HttpService getHttpService() {
        return httpService;
    }

    public DatabaseService getDatabaseService() {
        return databaseService;
    }

    public KafkaService getKafkaService() {
        return kafkaService;
    }
}
