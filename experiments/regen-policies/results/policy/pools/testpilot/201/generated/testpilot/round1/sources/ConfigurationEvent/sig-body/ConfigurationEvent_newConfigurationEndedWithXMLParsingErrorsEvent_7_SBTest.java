package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationEndedWithXMLParsingErrorsEvent_7_SBTest {

    @Test
    public void testNewConfigurationEndedWithXMLParsingErrorsEvent() {
        // Arrange: create a dummy data object
        Object dummyData = new Object();

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(dummyData);

        // Assert: the event should not be null
        assertNotNull("The returned ConfigurationEvent should not be null", event);

        // Assert: the event type must be CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS
        assertEquals(
                "Event type should be CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS",
                ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS,
                event.getEventType()
        );

        // Assert: the data stored in the event must be the same instance we passed in
        assertSame(
                "The data stored in the event should be the same object passed to the factory method",
                dummyData,
                event.getData()
        );
    }
}
