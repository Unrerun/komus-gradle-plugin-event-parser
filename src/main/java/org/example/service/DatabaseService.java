package org.example.service;

import org.example.model.Event;

/**
 * Интерфейс для сервиса работы с базой данных.
 */
public interface DatabaseService {

    void saveEvent(Event event);

    Event getEvent(int id);

    int getEventCount();
}
