package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigurationEvent#newConfigurationChangeDetectorRunningEvent(Object)}.
 */
public class ConfigurationEvent_newConfigurationChangeDetectorRunningEvent_1_STest {

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent() {
        // Arrange – a simple payload object
        String payload = "test-payload";

        // Act – create the event using the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(payload);

        // Assert – the event must not be null
        assertNotNull("The returned ConfigurationEvent must not be null", event);

        // Assert – the stored data must be exactly the payload we passed
        // The test class is in the same package, so we can call the package‑private getter directly.
        assertSame("The event data should be the same instance that was supplied",
                payload, event.getData());

        // Assert – the event type must be the enum constant CHANGE_DETECTOR_RUNNING
        assertEquals("The event type should be CHANGE_DETECTOR_RUNNING",
                ConfigurationEvent.Type.CHANGE_DETECTOR_RUNNING, event.getType());
    }
}
