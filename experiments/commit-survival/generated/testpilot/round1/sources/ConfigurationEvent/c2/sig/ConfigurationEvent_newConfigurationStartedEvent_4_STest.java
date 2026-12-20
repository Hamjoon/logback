package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationStartedEvent_4_STest {

    @Test
    public void testNewConfigurationStartedEvent() {
        // Arrange: create a distinct data object
        Object data = new Object();

        // Act: capture time before and after the factory call
        long before = System.currentTimeMillis();
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(data);
        long after = System.currentTimeMillis();

        // Assert: the event is not null
        assertNotNull(event);

        // Assert: the type must be START
        assertEquals(ConfigurationEvent.Type.START, event.getType());

        // Assert: the data payload must be the same instance we passed
        assertSame(data, event.getData());

        // Assert: the timestamp must be within the window delimited by before/after
        long timestamp = event.getTimestamp();
        assertTrue("Timestamp should be >= before call", timestamp >= before);
        assertTrue("Timestamp should be <= after call", timestamp <= after);
    }
}
