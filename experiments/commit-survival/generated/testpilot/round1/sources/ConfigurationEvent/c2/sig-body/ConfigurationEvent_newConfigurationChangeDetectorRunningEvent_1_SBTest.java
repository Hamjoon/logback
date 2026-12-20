package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationEvent_newConfigurationChangeDetectorRunningEvent_1_SBTest {

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent() {
        // Arrange: create a distinct data object to be passed to the factory method
        Object data = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(data);

        // Assert: the returned event must not be null
        assertNotNull("The event should not be null", event);

        // Assert: the event type must be CHANGE_DETECTOR_RUNNING
        assertEquals("Event type should be CHANGE_DETECTOR_RUNNING",
                EventType.CHANGE_DETECTOR_RUNNING, event.getEventType());

        // Assert: the data stored in the event must be the same instance that was supplied
        assertSame("Event data should be the same instance passed to the factory method",
                data, event.getData());

        // Additional Hamcrest style assertion for completeness
        assertThat(event, allOf(
                hasProperty("eventType", equalTo(EventType.CHANGE_DETECTOR_RUNNING)),
                hasProperty("data", sameInstance(data))
        ));
    }
}
