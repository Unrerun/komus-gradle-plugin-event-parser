package org.example.mocks;

import com.google.gson.Gson;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.model.Event;
import org.example.service.KafkaService;
import org.example.service.KafkaServiceImpl;

import java.util.ArrayList;
import java.util.List;

/**
 * Mock-реализация сервиса отправки сообщений в Kafka для тестирования.
 * Хранит сообщения в памяти и предоставляет методы для проверки отправленных сообщений.
 */
public class MockKafkaService implements KafkaService {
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
            logger.info("Mock Kafka: Событие отправлено, ID события: " + event.getId());
        } catch (Exception e) {
            logger.error("Ошибка при отправке Kafka сообщения: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public List<String> getMessages() {
        return kafkaServiceImpl.getMessages();
    }


}
