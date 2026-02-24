package org.example.service;

import org.example.model.Event;

import java.util.List;

/**
 * Интерфейс для сервиса отправки сообщений в Kafka.
 */
public interface KafkaService {

    void sendEvent(Event event);

    List<String> getMessages();
}
