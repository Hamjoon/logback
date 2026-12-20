package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConfigurationEvent_newConfigurationStartedEvent_4_SBTest {

    @Test
    public void testNewConfigurationStartedEvent() {
        // Arrange: create a sample data object
        String sampleData = "sample configuration data";

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(sampleData);

        // Assert: the returned event should not be null
        assertNotNull("The event should not be null", event);

        // Assert: the event type must be CONFIGURATION_STARTED
        assertEquals("Event type should be CONFIGURATION_STARTED",
                ConfigurationEvent.EventType.CONFIGURATION_STARTED,
                event.getEventType());

        // Assert: the data stored in the event must be the same object we passed
        assertSame("Event data should be the same instance as the input",
                sampleData,
                event.getData());

        // Additional expressive assertion using Hamcrest (optional but demonstrates usage)
        assertThat("Event type matches expected enum constant",
                event.getEventType(),
                Matchers.is(ConfigurationEvent.EventType.CONFIGURATION_STARTED));
    }
}
