package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigurationEvent#newConfigurationChangeDetectedEvent(Object)}.
 */
public class ConfigurationEvent_newConfigurationChangeDetectedEvent_3_SBTest {

    @Test
    public void testNewConfigurationChangeDetectedEvent() {
        // Arrange: create a sample payload object
        String payload = "sample-data";

        // Act: invoke the factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(payload);

        // Assert: the event must not be null
        assertNotNull("The returned ConfigurationEvent should not be null", event);

        // Assert: the event type must be CHANGE_DETECTED
        assertEquals("Event type should be CHANGE_DETECTED",
                ConfigurationEvent.EventType.CHANGE_DETECTED,
                event.getEventType());

        // Assert: the data stored in the event must be the same instance we passed in
        assertSame("Event data should be the same object that was supplied",
                payload,
                event.getData());

        // Additional sanity check using Hamcrest (optional but demonstrates usage)
        assertThat("Event type should be CHANGE_DETECTED (hamcrest)",
                event.getEventType(),
                Matchers.is(ConfigurationEvent.EventType.CHANGE_DETECTED));
    }
}
