package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.Type;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigurationEvent#newConfigurationChangeDetectorRegisteredEvent(Object)}.
 */
public class ConfigurationEvent_newConfigurationChangeDetectorRegisteredEvent_2_STest {

    @Test
    public void testNewConfigurationChangeDetectorRegisteredEvent() {
        // Arrange: create a dummy data object (could be a mock or a simple value)
        Object dummyData = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(dummyData);

        // Assert: the returned event must not be null
        assertNotNull("The event should not be null", event);

        // Assert: the type of the event must be CONFIGURATION_CHANGE_DETECTOR_REGISTERED
        assertThat("Event type should be CONFIGURATION_CHANGE_DETECTOR_REGISTERED",
                event.getType(), Matchers.is(Type.CONFIGURATION_CHANGE_DETECTOR_REGISTERED));

        // Assert: the data stored in the event must be the same instance we passed in
        assertSame("Event data should be the same object that was supplied", dummyData, event.getData());
    }
}
