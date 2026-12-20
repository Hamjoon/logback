package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationEvent_newConfigurationChangeDetectorRunningEvent_1_SBTest {

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent() {
        // Arrange: create a distinct data object
        Object data = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(data);

        // Assert: the returned event is not null
        assertNotNull("The event should not be null", event);

        // Assert: the event type must be CHANGE_DETECTOR_RUNNING
        assertEquals("Event type should be CHANGE_DETECTOR_RUNNING",
                ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING,
                event.getEventType());

        // Assert: the data stored in the event must be the same instance we passed
        assertSame("Event data should be the same object that was supplied", data, event.getData());

        // Additional Hamcrest style assertions for completeness
        assertThat(event.getEventType(), is(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING));
        assertThat(event.getData(), sameInstance(data));
    }
}
