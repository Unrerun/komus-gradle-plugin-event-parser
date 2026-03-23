package org.example.mocks;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.model.Event;
import org.example.service.KafkaServiceImpl;
import org.example.service.ServiceInterface;

import java.util.ArrayList;
import java.util.List;

/**
 * Mock-реализация сервиса отправки сообщений в Kafka для тестирования.
 * Хранит сообщения в памяти и предоставляет методы для проверки отправленных сообщений.
 */
public class MockKafkaService implements ServiceInterface, MockInterface {
    private static final Logger logger = LogManager.getLogger(MockKafkaService.class);
    private final KafkaServiceImpl kafkaServiceImpl;
    private final List<Event> receivedEvents;

    public MockKafkaService() {
        this.kafkaServiceImpl = new KafkaServiceImpl();
        this.receivedEvents = new ArrayList<>();
    }

    @Override
    public void sendEvent(Event event) {
        receivedEvents.add(event);
        try {
            // Используем KafkaServiceImpl для отправки сообщения
            kafkaServiceImpl.sendEvent(event);
            logger.info("Mock Kafka: Событие отправлено, ID события: {}", event.getId());
        } catch (Exception e) {
            logger.error("Ошибка при отправке Kafka сообщения: {}", e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void processEvent(Event event) {
        sendEvent(event);
    }

    @Override
    public List<String> getMessages() {
        return kafkaServiceImpl.getMessages();
    }

    @Override
    public void reset() {
        receivedEvents.clear();
        kafkaServiceImpl.getMessages().clear();
        logger.info("Mock Kafka: Сервис сброшен в начальное состояние");
    }

    @Override
    public int getProcessedCount() {
        return receivedEvents.size();
    }

    @Override
    public boolean wasProcessed(int id) {
        return receivedEvents.stream().anyMatch(event -> event.getId() == id);
    }

    @Override
    public void saveEvent(Event event) {
        // Для Kafka сервиса операция saveEvent не применима
        throw new UnsupportedOperationException("Метод saveEvent не поддерживается в MockKafkaService");
    }

    @Override
    public Event getEvent(int id) {
        // Для Kafka сервиса операция getEvent не применима
        throw new UnsupportedOperationException("Метод getEvent не поддерживается в MockKafkaService");
    }

    @Override
    public int getEventCount() {
        // Для Kafka сервиса операция getEventCount не применима
        throw new UnsupportedOperationException("Метод getEventCount не поддерживается в MockKafkaService");
    }

    @Override
    public String getEndpoint() {
        // Для Kafka сервиса операция getEndpoint не применима
        throw new UnsupportedOperationException("Метод getEndpoint не поддерживается в MockKafkaService");
    }
}
