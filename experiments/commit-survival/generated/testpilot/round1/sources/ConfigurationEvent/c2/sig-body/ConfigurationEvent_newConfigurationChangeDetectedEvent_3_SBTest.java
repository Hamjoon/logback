package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationEvent_newConfigurationChangeDetectedEvent_3_SBTest {

    @Test
    public void testNewConfigurationChangeDetectedEvent() {
        // Arrange: create a distinct data object to be passed to the factory method
        Object data = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(data);

        // Assert: the returned event must not be null
        assertNotNull("The event should not be null", event);

        // Assert: the event type must be CHANGE_DETECTED
        assertThat("Event type should be CHANGE_DETECTED",
                event.getEventType(),
                is(ConfigurationEvent.EventType.CHANGE_DETECTED));

        // Assert: the data stored in the event must be the same instance that was supplied
        assertSame("Event data should be the same object that was passed in", data, event.getData());
    }
}
