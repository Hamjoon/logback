package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigurationEvent#newConfigurationStartedEvent(Object)}.
 */
public class ConfigurationEvent_newConfigurationStartedEvent_4_STest {

    @Test
    public void testNewConfigurationStartedEvent() {
        // Arrange: create a mock payload that will be stored in the event
        Object payload = Mockito.mock(Object.class);

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(payload);

        // Assert: the event must be non‑null
        assertNotNull("The returned ConfigurationEvent should not be null", event);

        // Assert: the type must be CONFIGURATION_STARTED
        assertEquals("Event type should be CONFIGURATION_STARTED",
                ConfigurationEvent.Type.CONFIGURATION_STARTED, event.getType());

        // Assert: the data stored in the event must be the same instance we passed in
        assertSame("Event data should be the same object that was supplied", payload, event.getData());

        // Optional sanity check: timestamp should be a positive value (greater than zero)
        assertTrue("Timestamp should be a positive number", event.getTimestamp() > 0);
    }
}
