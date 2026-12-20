package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigurationEvent#newConfigurationChangeDetectorRunningEvent(Object)}.
 */
public class ConfigurationEvent_newConfigurationChangeDetectorRunningEvent_1_SBTest {

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent() {
        // Arrange: create a sample payload
        String payload = "sample-data";

        // Act: invoke the factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(payload);

        // Assert: the event must not be null
        assertNotNull("The returned ConfigurationEvent should not be null", event);

        // Assert: the event type must be CHANGE_DETECTOR_RUNNING
        assertEquals("Event type should be CHANGE_DETECTOR_RUNNING",
                ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING,
                event.getEventType());

        // Assert: the data stored in the event must be the same object we passed in
        assertSame("Event data should be the same instance that was supplied",
                payload,
                event.getData());

        // Additional Hamcrest style check (optional, demonstrates usage)
        assertThat("Event type matches expected enum constant",
                event.getEventType(),
                Matchers.is(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING));
    }
}
