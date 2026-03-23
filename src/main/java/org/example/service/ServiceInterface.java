package org.example.service;

import org.example.model.Event;

import java.io.IOException;
import java.util.List;

/**
 * Общий интерфейс для всех сервисов приложения.
 * Предоставляет методы для обработки, сохранения и отправки событий.
 */
public interface ServiceInterface {

    // Общие методы для всех сервисов

    /**
     * Обрабатывает событие в соответствии с логикой конкретного сервиса.
     * @param event событие для обработки
     */
    void processEvent(Event event);

    /**
     * Возвращает количество обработанных событий.
     * @return количество обработанных событий
     */
    int getProcessedCount();

    /**
     * Сбрасывает состояние сервиса в начальное.
     */
    void reset();

    /**
     * Проверяет, был ли обработан объект с указанным идентификатором.
     * @param id идентификатор события
     * @return true, если событие было обработано, иначе false
     */
    boolean wasProcessed(int id);

    // Методы для работы с базой данных

    /**
     * Сохраняет событие в базе данных.
     * @param event событие для сохранения
     */
    void saveEvent(Event event);

    /**
     * Получает событие из базы данных по его идентификатору.
     * @param id идентификатор события
     * @return событие или null, если не найдено
     */
    Event getEvent(int id);

    /**
     * Возвращает количество событий в базе данных.
     * @return количество событий
     */
    int getEventCount();

    // Методы для HTTP сервиса

    /**
     * Отправляет событие через HTTP.
     * @param event событие для отправки
     * @throws IOException в случае ошибки отправки
     */
    void sendEvent(Event event) throws IOException;

    /**
     * Возвращает endpoint для HTTP запросов.
     * @return endpoint URL
     */
    String getEndpoint();

    // Методы для Kafka сервиса

    /**
     * Возвращает список всех сообщений, отправленных в Kafka.
     * @return список сообщений
     */
    List<String> getMessages();
}
