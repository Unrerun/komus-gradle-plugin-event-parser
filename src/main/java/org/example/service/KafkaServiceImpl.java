package org.example.service;

import com.google.gson.Gson;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.model.Event;

import java.util.ArrayList;
import java.util.List;

/**
 * Mock-реализация сервиса отправки сообщений в Kafka.
 * Хранит сообщения в памяти для тестирования.
 */
public class KafkaServiceImpl implements KafkaService {
    private static final Logger logger = LogManager.getLogger(KafkaServiceImpl.class);
    private final List<String> messages;
    private final Gson gson;

    public KafkaServiceImpl() {
        this.messages = new ArrayList<>();
        this.gson = new Gson();
    }

    @Override
    public void sendEvent(Event event) {
        String message = gson.toJson(event);
        messages.add(message);
        logger.info("Kafka: Сообщение отправлено: {}", message);
    }

    @Override
    public List<String> getMessages() {
        return new ArrayList<>(messages);
    }

    public void clear() {
        messages.clear();
    }
}
