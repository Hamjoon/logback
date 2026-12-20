package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationEndedWithXMLParsingErrorsEvent_6_SBTest {

    @Test
    public void testNewConfigurationEndedWithXMLParsingErrorsEvent() {
        // Arrange: create a sample data object
        String sampleData = "sample error details";

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(sampleData);

        // Assert: the event type must be CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS
        assertEquals("Event type should indicate XML parsing errors",
                EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS,
                event.getEventType());

        // Assert: the data stored in the event must be the same instance we passed
        assertSame("Event data should be the same object supplied to the factory method",
                sampleData,
                event.getData());
    }
}
