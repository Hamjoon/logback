package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigurationEvent#newConfigurationChangeDetectorRegisteredEvent(Object)}.
 */
public class ConfigurationEvent_newConfigurationChangeDetectorRegisteredEvent_2_SBTest {

    @Test
    public void testNewConfigurationChangeDetectorRegisteredEvent() {
        // Arrange: create a distinct data object to pass to the factory method
        Object expectedData = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(expectedData);

        // Assert: the returned event must not be null
        assertNotNull("The event should not be null", event);

        // Assert: the event type must be CHANGE_DETECTOR_REGISTERED
        assertEquals("Event type should be CHANGE_DETECTOR_REGISTERED",
                ConfigurationEvent.EventType.CHANGE_DETECTOR_REGISTERED,
                event.getEventType());

        // Assert: the data stored in the event must be the same instance we supplied
        assertSame("Event data should be the same instance passed to the factory method",
                expectedData,
                event.getData());
    }
}
