package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationEndedSuccessfullyEvent_6_STest {

    @Test
    public void testNewConfigurationEndedSuccessfullyEvent() {
        // arrange
        String expectedData = "sample-data";

        // act
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(expectedData);

        // assert
        assertNotNull("The returned ConfigurationEvent must not be null", event);
        // verify the event type is END_SUCCESS
        assertEquals("The event type should be END_SUCCESS",
                ConfigurationEvent.Type.END_SUCCESS, event.getType());
        // verify the data payload is the same object that was supplied
        assertSame("The event data should be the same instance that was passed in",
                expectedData, event.getData());
        // a timestamp should be set (greater than zero)
        assertTrue("The event timestamp should be a positive value",
                event.getTimestamp() > 0);
    }
}
