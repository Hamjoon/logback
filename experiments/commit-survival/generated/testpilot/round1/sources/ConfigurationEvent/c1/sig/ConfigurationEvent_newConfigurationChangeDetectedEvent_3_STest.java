package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.Type;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationChangeDetectedEvent_3_STest {

    @Test
    public void testNewConfigurationChangeDetectedEvent() {
        // Arrange: create a distinct data object to pass to the factory method
        Object data = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(data);

        // Assert: the returned event must not be null
        assertNotNull("The event should not be null", event);
        // Assert: the type must be CHANGE_DETECTED
        assertEquals("The event type should be CHANGE_DETECTED",
                Type.CHANGE_DETECTED, event.getType());
        // Assert: the data stored in the event must be the same instance we supplied
        assertSame("The event data should be the same object passed to the factory",
                data, event.getData());
    }
}
