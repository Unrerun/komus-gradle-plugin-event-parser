
package org.example;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.model.Event;
import org.example.service.EventService;
import org.gradle.api.DefaultTask;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.tasks.InputFile;
import org.gradle.api.tasks.TaskAction;

import java.util.List;

public abstract class EventProcessingTask extends DefaultTask {
    private static final Logger logger = LogManager.getLogger(EventProcessingTask.class);
    @InputFile
    public abstract RegularFileProperty getEventsFile();

    @TaskAction
    public void processEvents() {
        String filePath = getEventsFile().get().getAsFile().getAbsolutePath();

        EventService eventService = new EventService();
        try {
            List<Event> events = eventService.loadEventsFromContent(filePath);

            logger.info("Загружено {} событий из файла: {}", events.size(), filePath);

            for (Event event : events) {
                logger.info("\nОбработка события ID: " + event.getId() + 
                                 ", Тип: " + event.getActionType() + 
                                 ", Имя: " + event.getEventName());
                eventService.processEvent(event);
            }

            logger.info("\nОбработка всех событий завершена успешно.");
        } finally {
            eventService.close();
        }
    }
}
