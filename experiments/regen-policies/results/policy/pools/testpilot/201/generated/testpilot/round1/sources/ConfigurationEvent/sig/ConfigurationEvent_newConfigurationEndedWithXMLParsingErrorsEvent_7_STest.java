package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationEndedWithXMLParsingErrorsEvent_7_STest {

    @Test
    public void testNewConfigurationEndedWithXMLParsingErrorsEvent() {
        // non‑null payload
        String payload = "sample payload";
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(payload);

        assertNotNull("The returned ConfigurationEvent must not be null", event);
        assertSame("The data stored in the event must be the same instance that was supplied",
                payload, event.getData());
        assertEquals("The event type must indicate a configuration end with XML parsing errors",
                ConfigurationEvent.Type.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS,
                event.getType());

        // null payload – the method should still create a valid event
        ConfigurationEvent nullEvent = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(null);

        assertNotNull("The returned ConfigurationEvent must not be null even when data is null", nullEvent);
        assertNull("The data stored in the event must be null when a null payload is supplied",
                nullEvent.getData());
        assertEquals("The event type must still indicate a configuration end with XML parsing errors",
                ConfigurationEvent.Type.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS,
                nullEvent.getType());
    }
}
