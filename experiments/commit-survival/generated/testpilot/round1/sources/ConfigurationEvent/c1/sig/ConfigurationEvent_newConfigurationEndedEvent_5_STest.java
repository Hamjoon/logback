package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationEndedEvent_5_STest {

    @Test
    public void testNewConfigurationEndedEvent() {
        // arrange
        String expectedData = "sample-data";

        // act
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedEvent(expectedData);

        // assert
        assertNotNull("The returned ConfigurationEvent should not be null", event);
        assertEquals("The event action should be END",
                ConfigurationEvent.Action.END, event.getAction());
        assertSame("The event data should be the same object passed to the factory method",
                expectedData, event.getData());

        // also verify that a null payload is handled correctly
        ConfigurationEvent nullEvent = ConfigurationEvent.newConfigurationEndedEvent(null);
        assertNotNull("Event with null data should still be created", nullEvent);
        assertEquals("Action should still be END for null data",
                ConfigurationEvent.Action.END, nullEvent.getAction());
        assertNull("Data should be null when null is passed", nullEvent.getData());
    }
}
