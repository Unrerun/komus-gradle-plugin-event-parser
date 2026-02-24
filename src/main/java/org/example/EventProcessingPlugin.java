
package org.example;

import org.gradle.api.Plugin;
import org.gradle.api.Project;

public class EventProcessingPlugin implements Plugin<Project> {
    @Override
    public void apply(Project project) {
        project.getExtensions().create("eventProcessing", EventProcessingExtension.class);

        project.getTasks().register("processEvents", EventProcessingTask.class, task -> {
            task.getEventsFile().set(project.getLayout().getProjectDirectory().file(
                project.getExtensions().getByType(EventProcessingExtension.class).getEventsFile()
            ));
        });
    }
}
