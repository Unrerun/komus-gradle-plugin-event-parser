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
public class KafkaServiceImpl implements ServiceInterface {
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

    @Override
    public void reset() {
        clear();
        logger.info("Kafka Service: Reset completed");
    }

    @Override
    public void processEvent(Event event) {
        sendEvent(event);
    }

    @Override
    public int getProcessedCount() {
        return getMessages().size();
    }

    @Override
    public boolean wasProcessed(int id) {
        // В базовой реализации Kafka сервиса нет отслеживания ID отправленных сообщений
        // Этот метод может быть переопределен в подклассах
        throw new UnsupportedOperationException("Метод wasProcessed не поддерживается в базовой реализации");
    }

    @Override
    public void saveEvent(Event event) {
        // Для Kafka сервиса операция saveEvent не применима
        throw new UnsupportedOperationException("Метод saveEvent не поддерживается в KafkaServiceImpl");
    }

    @Override
    public Event getEvent(int id) {
        // Для Kafka сервиса операция getEvent не применима
        throw new UnsupportedOperationException("Метод getEvent не поддерживается в KafkaServiceImpl");
    }

    @Override
    public int getEventCount() {
        // Для Kafka сервиса операция getEventCount не применима
        throw new UnsupportedOperationException("Метод getEventCount не поддерживается в KafkaServiceImpl");
    }


    @Override
    public String getEndpoint() {
        // Для Kafka сервиса операция getEndpoint не применима
        throw new UnsupportedOperationException("Метод getEndpoint не поддерживается в KafkaServiceImpl");
    }
}
