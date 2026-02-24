
package org.example;

import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;

public abstract class EventProcessingExtension {
    @Input
    public abstract Property<String> getEventsFile();

    public EventProcessingExtension() {
        getEventsFile().convention("./events.json");
    }
}
