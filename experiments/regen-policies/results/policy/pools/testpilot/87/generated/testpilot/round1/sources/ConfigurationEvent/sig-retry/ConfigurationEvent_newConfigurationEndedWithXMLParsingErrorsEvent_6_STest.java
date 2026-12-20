package ch.qos.logback.core.spi;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationEndedWithXMLParsingErrorsEvent_6_STest {

    @Test
    public void testNewConfigurationEndedWithXMLParsingErrorsEvent() throws Exception {
        // Arrange: create a dummy data object that will be attached to the event
        Object dummyData = new Object();

        // Act: invoke the static factory method under test
        ConfigurationEvent event = ConfigurationEvent
                .newConfigurationEndedWithXMLParsingErrorsEvent(dummyData);

        // Assert: the returned event must not be null
        assertNotNull("The event should not be null", event);

        // Assert: the data stored in the event must be the same instance we passed in
        assertSame("The event data should be the same object supplied to the factory method",
                dummyData, event.getData());

        // Assert: the event type must indicate END_WITH_XML_PARSING_ERRORS.
        // We use reflection to avoid compile‑time coupling to the exact enum name.
        Field typeField = ConfigurationEvent.class.getDeclaredField("type");
        typeField.setAccessible(true);
        Object typeValue = typeField.get(event);
        assertNotNull("The event type field should not be null", typeValue);
        assertEquals("The event type should indicate XML parsing errors",
                "END_WITH_XML_PARSING_ERRORS", typeValue.toString());
    }
}
