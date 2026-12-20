package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationChangeDetectorRunningEvent_1_STest {

    @Test
    public void testNewConfigurationChangeDetectorRunningEvent() {
        // arrange – a distinct payload object
        Object payload = new Object();

        // act – create the event using the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(payload);

        // assert – the event must be non‑null
        assertNotNull("The factory method must return a non‑null ConfigurationEvent", event);

        // assert – the event type must be CONFIGURATION_CHANGE_DETECTOR_RUNNING
        assertEquals("The event type should be CONFIGURATION_CHANGE_DETECTOR_RUNNING",
                ConfigurationEvent.Type.CONFIGURATION_CHANGE_DETECTOR_RUNNING,
                event.getType());

        // assert – the data stored in the event must be the same instance we supplied
        assertSame("The event data should be the exact object passed to the factory method",
                payload,
                event.getData());
    }
}
