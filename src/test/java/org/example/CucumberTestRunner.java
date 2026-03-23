
package org.example;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"org.example.steps", "org.example.hooks"},
        plugin = {"pretty", "html:target/cucumber-report"},
        tags = "@event_processing"
)
public class CucumberTestRunner {
}
