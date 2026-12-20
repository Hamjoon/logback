package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigurationEvent#newConfigurationEndedEvent(Object)}.
 */
public class ConfigurationEvent_newConfigurationEndedEvent_5_SBTest {

    @Test
    public void testNewConfigurationEndedEvent() {
        // Arrange: create a distinct data object to be passed to the factory method
        Object expectedData = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedEvent(expectedData);

        // Assert: the returned event must not be null
        assertNotNull("The event should not be null", event);

        // Assert: the event type must be CONFIGURATION_ENDED
        assertEquals("Event type should be CONFIGURATION_ENDED",
                ConfigurationEvent.EventType.CONFIGURATION_ENDED,
                event.getEventType());

        // Assert: the data stored in the event must be the same instance we supplied
        assertSame("Event data should be the same object passed to the factory",
                expectedData,
                event.getData());

        // Additional sanity check using Hamcrest (optional but demonstrates usage)
        assertThat(event.getEventType(), Matchers.is(ConfigurationEvent.EventType.CONFIGURATION_ENDED));
        assertThat(event.getData(), Matchers.sameInstance(expectedData));
    }
}
