package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.Type;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationEvent_newConfigurationChangeDetectedEvent_3_STest {

    @Test
    public void testNewConfigurationChangeDetectedEvent() {
        // Arrange: create a distinct data object to be passed to the factory method
        String testData = "sample-data";

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(testData);

        // Assert: the returned event must not be null
        assertNotNull("The event should not be null", event);

        // Assert: the event type must be CHANGE_DETECTED
        assertThat("Event type should be CHANGE_DETECTED",
                event.getType(), is(Type.CHANGE_DETECTED));

        // Assert: the data stored in the event must be the same instance we supplied
        assertThat("Event data should be the same object passed to the factory",
                event.getData(), sameInstance(testData));
    }
}
