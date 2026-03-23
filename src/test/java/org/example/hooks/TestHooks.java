package org.example.hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.di.ServiceContainer;

/**
 * Класс для управления хуками Cucumber.
 * Содержит методы, выполняющиеся до и после каждого сценария.
 */
public class TestHooks {
    private static final Logger logger = LogManager.getLogger(TestHooks.class);

    @Before(order = 1)
    public void beforeScenario() {
        logger.info("=== Начало выполнения сценария ===");
        // Сбрасываем контейнер перед каждым сценарием
        ServiceContainer.reset();
    }

    @After(order = 1)
    public void afterScenario() {
        logger.info("=== Завершение выполнения сценария ===");
        // Очищаем ресурсы после выполнения сценария
        ServiceContainer.reset();
    }
}
