package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigurationEvent#newConfigurationEndedSuccessfullyEvent(Object)}.
 */
public class ConfigurationEvent_newConfigurationEndedSuccessfullyEvent_5_SBTest {

    @Test
    public void testNewConfigurationEndedSuccessfullyEvent() {
        // Arrange: create a sample payload
        String payload = "sample-data";

        // Act: invoke the factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(payload);

        // Assert: the event must not be null
        assertNotNull("The returned ConfigurationEvent should not be null", event);

        // Assert: the event type must be CONFIGURATION_ENDED_SUCCESSFULLY
        assertEquals("Event type should be CONFIGURATION_ENDED_SUCCESSFULLY",
                ConfigurationEvent.EventType.CONFIGURATION_ENDED_SUCCESSFULLY,
                event.getEventType());

        // Assert: the data stored in the event must be the same object we passed
        assertSame("Event data should be the same instance as the supplied payload",
                payload, event.getData());

        // Additional sanity check using Hamcrest matcher
        assertThat(event.getData(), Matchers.equalTo(payload));
    }
}
