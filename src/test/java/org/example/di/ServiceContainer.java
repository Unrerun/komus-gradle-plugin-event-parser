package org.example.di;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.mocks.MockDatabaseService;
import org.example.mocks.MockHttpService;
import org.example.mocks.MockKafkaService;
import org.example.service.EventService;
import org.example.service.ServiceInterface;

/**
 * Контейнер для управления зависимостями в тестах.
 * Реализует паттерн Dependency Injection (DI) с ленивой инициализацией.
 * Во время выполнения теста инициализируется только тот сервис, который нужен.
 */
public class ServiceContainer {
    private static final Logger logger = LogManager.getLogger(ServiceContainer.class);
    private static ServiceContainer instance;

    private MockHttpService mockHttpService;
    private MockDatabaseService mockDatabaseService;
    private MockKafkaService mockKafkaService;
    private EventService eventService;
    private String currentServiceType;

    private ServiceContainer() {
        // Ленивая инициализация - сервисы создаются только при запросе
    }

    /**
     * Получает единственный экземпляр контейнера (Singleton).
     * @return экземпляр ServiceContainer
     */
    public static synchronized ServiceContainer getInstance() {
        if (instance == null) {
            instance = new ServiceContainer();
        }
        return instance;
    }

    /**
     * Сбрасывает контейнер и создает новый экземпляр.
     * Используется для изоляции тестов.
     */
    public static synchronized void reset() {
        if (instance != null) {
            instance.cleanup();
            instance = null;
        }
    }

    /**
     * Инициализирует сервис указанного типа и деинициализирует остальные.
     * @param serviceType тип сервиса для инициализации (HTTP, DB или KAFKA)
     */
    public void initService(String serviceType) {
        if (!serviceType.equals(currentServiceType)) {
            cleanup();

            switch (serviceType) {
                case "HTTP":
                    mockHttpService = new MockHttpService();
                    eventService = new EventService(mockHttpService, null, null);
                    break;
                case "DB":
                    mockDatabaseService = new MockDatabaseService();
                    eventService = new EventService(null, mockDatabaseService, null);
                    break;
                case "KAFKA":
                    mockKafkaService = new MockKafkaService();
                    eventService = new EventService(null, null, mockKafkaService);
                    break;
                default:
                    throw new IllegalArgumentException("Неизвестный тип сервиса: " + serviceType);
            }

            currentServiceType = serviceType;
            logger.info("Initialized {} service", serviceType);
        }
    }


    /**
     * Очищает ресурсы контейнера.
     */
    private void cleanup() {
        if (mockHttpService != null) {
            mockHttpService.reset();
            mockHttpService = null;
        }
        if (mockDatabaseService != null) {
            mockDatabaseService.reset();
            mockDatabaseService.close();
            mockDatabaseService = null;
        }
        if (mockKafkaService != null) {
            mockKafkaService.reset();
            mockKafkaService = null;
        }
        eventService = null;
        currentServiceType = null;
    }

    public MockHttpService getMockHttpService() {
        if (mockHttpService == null) {
            throw new IllegalStateException("HTTP service not initialized. Call initService(\"HTTP\") first.");
        }
        return mockHttpService;
    }

    public MockDatabaseService getMockDatabaseService() {
        if (mockDatabaseService == null) {
            throw new IllegalStateException("Database service not initialized. Call initService(\"DB\") first.");
        }
        return mockDatabaseService;
    }

    public MockKafkaService getMockKafkaService() {
        if (mockKafkaService == null) {
            throw new IllegalStateException("Kafka service not initialized. Call initService(\"KAFKA\") first.");
        }
        return mockKafkaService;
    }

    public EventService getEventService() {
        if (eventService == null) {
            throw new IllegalStateException("EventService not initialized. Call initService() first.");
        }
        return eventService;
    }

    public ServiceInterface getHttpService() {
        return getMockHttpService();
    }

    public ServiceInterface getDatabaseService() {
        return getMockDatabaseService();
    }

    public ServiceInterface getKafkaService() {
        return getMockKafkaService();
    }

    public String getCurrentServiceType() {
        return currentServiceType;
    }
}
