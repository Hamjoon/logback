package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationEndedWithXMLParsingErrorsEvent_6_STest {

    @Test
    public void testNewConfigurationEndedWithXMLParsingErrorsEvent() {
        // Arrange: create a dummy data object that will be attached to the event
        Object dummyData = new Object();

        // Act: invoke the static factory method under test
        ConfigurationEvent event = ConfigurationEvent
                .newConfigurationEndedWithXMLParsingErrorsEvent(dummyData);

        // Assert: the returned event must not be null
        assertNotNull("The event should not be null", event);

        // Assert: the event type must be END_WITH_XML_PARSING_ERRORS
        assertEquals("The event type should indicate XML parsing errors",
                ConfigurationEvent.Type.END_WITH_XML_PARSING_ERRORS,
                event.getType());

        // Assert: the data stored in the event must be the same instance we passed in
        assertSame("The event data should be the same object supplied to the factory method",
                dummyData, event.getData());
    }
}
