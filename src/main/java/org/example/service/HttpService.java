
package org.example.service;

import org.example.model.Event;

import java.io.IOException;

/**
 * Интерфейс для HTTP сервиса отправки событий.
 */
public interface HttpService {

    void sendEvent(Event event) throws IOException;


    String getEndpoint();
}
