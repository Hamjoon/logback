package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigurationEvent#newConfigurationEndedEvent(Object)}.
 */
public class ConfigurationEvent_newConfigurationEndedEvent_5_SBTest {

    @Test
    public void testNewConfigurationEndedEvent() {
        // Arrange: create a distinct data object to be stored in the event
        Object data = new Object();

        // Act: create the event using the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedEvent(data);

        // Assert: the event must not be null
        assertNotNull("The returned ConfigurationEvent should not be null", event);

        // Assert: the event type must be CONFIGURATION_ENDED
        assertEquals("Event type should be CONFIGURATION_ENDED",
                ConfigurationEvent.EventType.CONFIGURATION_ENDED,
                event.getEventType());

        // Assert: the data stored in the event must be the same instance we passed in
        assertSame("Event data should be the same object that was supplied", data, event.getData());

        // Additional Hamcrest style assertion (optional, demonstrates matcher usage)
        assertThat("Event type matcher", event.getEventType(),
                Matchers.is(ConfigurationEvent.EventType.CONFIGURATION_ENDED));
    }
}
